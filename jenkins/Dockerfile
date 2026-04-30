FROM jenkins/jenkins:lts-jdk21

USER root

# Install Maven and curl (curl is needed by the pipeline post-failure step)
RUN apt-get update && \
    apt-get update && \
    apt-get install -y jq &&\
    apt-get install -y maven curl && \
    apt-get clean && \
    rm -rf /var/lib/apt/lists/* \




USER jenkins
