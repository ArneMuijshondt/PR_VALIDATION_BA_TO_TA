pipeline {
    agent any

    // Maven and JDK 21 are pre-installed in the Docker image (see jenkins/Dockerfile).
    // If running Jenkins natively, ensure 'mvn' and Java 21 are on PATH.

    environment {
        // Add a 'Username with password' credential in Jenkins with ID 'github-token-userpw'.
        // Username = GitHub username, Password = GitHub PAT (repo scope).
        // Jenkins exposes GITHUB_TOKEN_PSW as the password (the actual PAT).
        GITHUB_TOKEN = credentials('github-token-userpw')
        GITHUB_REPO  = 'ArneMuijshondt/Testrepo'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                // tee to build.log so the failure handler can read it without rawBuild
                sh '''#!/bin/bash
set -o pipefail
mvn clean compile -B 2>&1 | tee build.log
'''
            }
        }

        stage('Test') {
            steps {
                sh '''#!/bin/bash
set -o pipefail
mvn test -B 2>&1 | tee -a build.log
'''
            }
            post {
                always {
                    junit allowEmptyResults: true,
                          testResults: '**/target/surefire-reports/*.xml'
                }
            }
        }
    }

    post {
        success {
            script {
                def prNumber = env.CHANGE_ID
                if (!prNumber) {
                    echo 'Not a PR build — skipping success notification'
                    return
                }

                def payload = groovy.json.JsonOutput.toJson([
                    event_type: 'jenkins-build-success',
                    client_payload: [
                        pr_number   : prNumber,
                        branch      : (env.CHANGE_BRANCH ?: env.BRANCH_NAME ?: 'unknown'),
                        build_url   : (env.BUILD_URL ?: ''),
                        build_number: (env.BUILD_NUMBER ?: ''),
                        job_name    : (env.JOB_NAME ?: '')
                    ]
                ])

                writeFile file: 'dispatch-payload.json', text: payload

                def httpStatus = sh(
                    script: '''
                        curl -s -o /dev/null -w '%{http_code}' \
                            -X POST \
                            -H "Authorization: token ${GITHUB_TOKEN_PSW}" \
                            -H "Accept: application/vnd.github.v3+json" \
                            -H "Content-Type: application/json" \
                            "https://api.github.com/repos/${GITHUB_REPO}/dispatches" \
                            --data-binary @dispatch-payload.json
                    ''',
                    returnStdout: true
                ).trim()

                if (httpStatus == '204') {
                    echo "Success notification triggered (HTTP ${httpStatus})"
                } else {
                    echo "Warning: success dispatch returned HTTP ${httpStatus}"
                }
            }
        }

        failure {
            script {
                // CHANGE_ID is set by the GitHub Branch Source plugin for PR builds.
                // For branch builds (no PR), there is nothing to notify.
                def prNumber = env.CHANGE_ID
                if (!prNumber) {
                    echo 'Not a PR build — skipping AI failure analysis'
                    return
                }

                // Upload full build log to a secret GitHub Gist so both the
                // analysis and future fixer workflows can fetch it independently.
                def logContent = sh(
                    script: 'cat build.log 2>/dev/null || echo "Build log not available"',
                    returnStdout: true
                ).trim()

                def gistPayload = groovy.json.JsonOutput.toJson([
                    description: "Jenkins build log — PR ${prNumber} build #${env.BUILD_NUMBER}",
                    'public'   : false,
                    files      : ['build.log': [content: logContent]]
                ])
                writeFile file: 'gist-payload.json', text: gistPayload

                sh '''
                    curl -s -X POST \
                        -H "Authorization: token ${GITHUB_TOKEN_PSW}" \
                        -H "Accept: application/vnd.github.v3+json" \
                        -H "Content-Type: application/json" \
                        "https://api.github.com/gists" \
                        --data-binary @gist-payload.json \
                        -o gist-response.json
                '''

                def gistUrl = sh(
                    script: "jq -r '.files[\"build.log\"].raw_url' gist-response.json",
                    returnStdout: true
                ).trim()

                def payload = groovy.json.JsonOutput.toJson([
                    event_type: 'jenkins-build-failure',
                    client_payload: [
                        pr_number   : prNumber,
                        branch      : (env.CHANGE_BRANCH ?: env.BRANCH_NAME ?: 'unknown'),
                        build_url   : (env.BUILD_URL ?: ''),
                        build_number: (env.BUILD_NUMBER ?: ''),
                        job_name    : (env.JOB_NAME ?: ''),
                        gist_url    : gistUrl
                    ]
                ])

                writeFile file: 'dispatch-payload.json', text: payload

                def httpStatus = sh(
                    script: '''
                        curl -s -o /dev/null -w '%{http_code}' \
                            -X POST \
                            -H "Authorization: token ${GITHUB_TOKEN_PSW}" \
                            -H "Accept: application/vnd.github.v3+json" \
                            -H "Content-Type: application/json" \
                            "https://api.github.com/repos/${GITHUB_REPO}/dispatches" \
                            --data-binary @dispatch-payload.json
                    ''',
                    returnStdout: true
                ).trim()

                if (httpStatus == '204') {
                    echo "AI failure analysis triggered successfully (HTTP ${httpStatus})"
                } else {
                    echo "Warning: repository_dispatch returned HTTP ${httpStatus} — check the GitHub token and repo name"
                }
            }
        }
    }
}
