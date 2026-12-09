# SPDX-FileCopyrightText: 2025 Swiss Confederation
#
# SPDX-License-Identifier: MIT

FROM bit-base-images-docker-hosted.nexus.bit.admin.ch/bit/eclipse-temurin:25-jre-ubi10-minimal

USER 0
EXPOSE 8080

WORKDIR /app

ENV JAR_FILE=swiyu-registry-trust-data-service.jar

ADD scripts/entrypoint.sh entrypoint.sh

# Update Java truststore
RUN set -uxe && \
    chmod g=u ./entrypoint.sh &&\
    chmod +x ./entrypoint.sh &&\
    chmod g=u $JAVA_HOME/lib/security/cacerts

COPY target/${JAR_FILE} /app/

USER 1001

ENTRYPOINT "./entrypoint.sh" "${JAR_FILE}"
