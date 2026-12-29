# Pin to base image of eclipse-temurin that supports python2, needed for TransVar
FROM eclipse-temurin:21-jre-jammy@sha256:c49679030e6d840bd2ec87f6f0fe4bef44f788db4b80128c2b09f71563aa1a7f
RUN apt-get update && apt-get install -fy unzip python2 python2-dev python-pip zlib1g-dev libncurses5-dev build-essential
RUN python2 -m pip install TransVar==2.3.4.20161215
COPY ./target/algo-jar-with-dependencies.jar /opt/app/serve.jar