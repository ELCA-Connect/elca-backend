
FROM maven:3.9.11-eclipse-temurin-21 AS otp-builder

WORKDIR /build

COPY keycloak-extensions/email-otp/pom.xml ./pom.xml

RUN mvn -B -DskipTests dependency:go-offline

COPY keycloak-extensions/email-otp/src ./src

RUN mvn -B -DskipTests clean package


FROM quay.io/keycloak/keycloak:26.8.0 AS keycloak-builder

COPY --from=otp-builder \
     --chown=keycloak:keycloak \
     /build/target/keycloak-email-otp-*.jar \
     /opt/keycloak/providers/keycloak-email-otp.jar

COPY --chown=keycloak:keycloak \
     keycloak-themes/elca-connect \
     /opt/keycloak/themes/elca-connect

USER root

RUN touch -m --date=@1743465600 /opt/keycloak/providers/*

USER keycloak

RUN /opt/keycloak/bin/kc.sh build \
    --db=postgres \
    --health-enabled=true \
    --metrics-enabled=true


FROM quay.io/keycloak/keycloak:26.8.0

COPY --from=keycloak-builder /opt/keycloak/ /opt/keycloak/

USER keycloak

ENTRYPOINT ["/opt/keycloak/bin/kc.sh"]

CMD ["start", "--optimized"]