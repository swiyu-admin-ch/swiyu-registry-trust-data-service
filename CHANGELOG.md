# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## 2.2.14

### Changed

- Upgrade ch.admin.bit.jeap:jeap-spring-boot-parent from 44.3.0 to 44.6.1

## 2.2.13

### Changed

- Upgrade ch.admin.bit.jeap:jeap-spring-boot-parent from 44.1.0 to 44.3.0

## 2.2.12

### Changed

- Upgrade ch.admin.bit.jeap:jeap-spring-boot-parent from 43.1.0 to 44.1.0

### Fixed

- Override commons-codec:commons-codec to 1.23.0 to remediate SNYK-JAVA-COMMONSCODEC-22391319 (high)

## 2.2.11

### Changed

- Upgrade ch.admin.bit.jeap:jeap-spring-boot-parent from 42.9.0 to 43.1.0

### Removed

- Remove obsolete jaxb-runtime, jaxb-core and txw2 CVE overrides now managed by the parent

## 2.2.10

### Changed

- Upgrade ch.admin.bit.jeap:jeap-spring-boot-parent from 42.8.0 to 42.9.0

### Fixed

- Override tools.jackson.core:jackson-core and jackson-databind to 3.3.1 to remediate SNYK-JAVA-TOOLSJACKSONCORE-24426172 (high)

## 2.2.9

### Changed

- Upgrade ch.admin.bit.jeap:jeap-spring-boot-parent from 42.7.0 to 42.8.0

### Fixed

- Upgrade org.glassfish.jaxb:jaxb-runtime, jaxb-core and txw2 from 4.0.9 to 4.0.10 to remediate SNYK-JAVA-ORGGLASSFISHJAXB-20883142 (CVE-2026-92877) and drop the Snyk ignore

## 2.2.8

### Changed

- Upgrade ch.admin.bit.jeap:jeap-spring-boot-parent from 42.6.1 to 42.7.0

## 2.2.7

### Changed

- Upgrade ch.admin.bit.jeap:jeap-spring-boot-parent from 42.3.0 to 42.6.1

## 2.2.6

### Fixed

- Add ch.admin.bit.jeap:jeap-spring-boot-db-rhos-starter to evict pooled PostgreSQL connections that became
  read-only after a failover or switchover (SQLSTATE `25006`)

## 2.2.5

### Changed

- Change Ping controller comment for homogeneity

## 2.2.4

### Changed

- Re-create the Snyk ignore for SNYK-JAVA-ORGGLASSFISHJAXB-20883142 (CVE-2026-92877, XXE in jaxb-core); 4.0.9 is still the latest release and no fix is published, re-verified on 2026-12-08

## 2.2.3

### Changed

- Upgrade the container base image from bit-base-images-docker-hosted.nexus.bit.admin.ch/bit/eclipse-temurin:25-jre-ubi9-minimal
  to bit-base-images-docker-hosted.nexus.bit.admin.ch/bit/eclipse-temurin:25-jre-ubi10-minimal

## 2.2.2

### Changed

- Upgrade ch.admin.bit.jeap:jeap-spring-boot-parent from 42.0.0 to 42.3.0
- Remove the stale jaxb-core Snyk ignore SNYK-JAVA-ORGGLASSFISHJAXB-20883142, which no longer matches any
  finding (the dependency tree no longer contains jaxb-core)
- Re-scan the dependency tree and the container image with Snyk: no open high or critical findings

## 2.2.1

### Changed

- Upgrade ch.admin.bit.jeap:jeap-spring-boot-parent from 41.45.1 to 42.0.0
- Remove the postgresql 42.7.15 override: the parent now manages 42.7.15
- Re-scan the dependency tree and the container image with Snyk: no open high or critical findings. The
  unfixed jaxb-core XXE finding SNYK-JAVA-ORGGLASSFISHJAXB-20883142 stays ignored until 2026-12-11

## 2.2.0

### Added

- Add the endpoint `GET /ping`, which responds with `200 OK` and an empty body, is reachable without
  authentication and is documented in Swagger as IF-007.019

## 2.1.2

### Changed

- Upgrade ch.admin.bit.jeap:jeap-spring-boot-parent from 41.45.0 to 41.45.1
- Keep the postgresql 42.7.15 override: the parent still manages 42.7.14
- Re-scan the dependency tree and the container image with Snyk: no open high or critical findings. The
  unfixed jaxb-core XXE finding SNYK-JAVA-ORGGLASSFISHJAXB-20883142 stays ignored until 2026-12-11

## 2.1.1

### Changed

- Upgrade ch.admin.bit.jeap:jeap-spring-boot-parent from 41.44.0 to 41.45.0
- Keep the postgresql 42.7.15 override: the parent still manages 42.7.14
- Re-scan the dependency tree and the container image with Snyk: no open high or critical findings. The
  unfixed jaxb-core XXE finding SNYK-JAVA-ORGGLASSFISHJAXB-20883142 stays ignored until 2026-12-11

## 2.1.0

### Added

- Add the endpoint `GET /api/v2/protected-issuance-authorization-trust-statement/latest`, which returns the
  newest active Protected Issuance Authorization Trust Statements (piaTS) of a given subject as a flat list,
  limited to the newest `maxStatementsPerGroup` statements (1 to 5, default 1) per vct they authorize issuance
  for. The mandatory `sub` parameter selects the subject; statements are ordered by vct and descending `iat`
- Add the endpoint `GET /api/v2/protected-verification-authorization-trust-statement/latest`, which returns the
  newest active Protected Verification Authorization Trust Statements (pvaTS) of a given subject as a flat
  list, limited to the newest `maxStatementsPerGroup` statements (1 to 5, default 1) per entry of their
  `authorized_fields` claim. A statement authorizing several fields is returned once. The mandatory `sub`
  parameter selects the subject; statements are ordered by authorized field and descending `iat`
- Document the 200 response of both latest endpoints in Swagger with an example

### Fixed

- Return 400 Bad Request instead of 500 Internal Server Error when a controller method parameter violates its
  bean validation constraint

## 2.0.1

### Changed

- Upgrade ch.admin.bit.jeap:jeap-spring-boot-parent from 41.42.0 to 41.44.0
- Remove the Spring Boot 4.1.3, Spring Framework 7.0.11 and Spring Security 7.1.3 overrides: the parent now
  manages Spring Boot 4.2.0, Spring Framework 7.1.0 and Spring Security 7.2.0
- Keep the postgresql 42.7.15 override: the parent still manages 42.7.14
- Re-scan the dependency tree and the container image with Snyk after the upgrade: no open high or critical
  findings. The unfixed jaxb-core XXE finding SNYK-JAVA-ORGGLASSFISHJAXB-20883142 stays ignored until
  2026-12-11

## 2.0.0

### Removed

- Remove TP1 and old non-compliance list endpoints

## 1.8.14

### Changed

- Upgrade ch.admin.bit.jeap:jeap-spring-boot-parent from 41.41.0 to 41.42.0
- Override postgresql to 42.7.15 to fix seven Snyk findings (four critical, three high) in
  org.postgresql:postgresql 42.7.14 (SQL injection, failing open, uncontrolled search path element)
- Re-scan the dependency tree and the container image with Snyk: no open high or critical findings. The
  Spring Boot 4.1.3, Spring Framework 7.0.11 and Spring Security 7.1.3 overrides stay in place because the
  jEAP parent 41.42.0 still manages Spring Boot 4.1.2, and the unfixed jaxb-core XXE finding
  SNYK-JAVA-ORGGLASSFISHJAXB-20883142 stays ignored until 2026-12-09

## 1.8.13

### Changed

- Override Spring Boot to 4.1.3, Spring Framework to 7.0.11 and Spring Security to 7.1.3 to fix seven Snyk
  findings (three critical, four high) in spring-boot-actuator, spring-boot-security, spring-beans,
  spring-core, spring-web, spring-security-core and spring-security-web; the latest jEAP parent 41.41.0
  still manages Spring Boot 4.1.2 and pins the Spring versions literally
- Re-scan the dependency tree and the container image with Snyk: no open high or critical findings

## 1.8.12

### Changed

- Update maven from 3.9.16 to 3.10.2
- Update postgres from 17.11 to 17.12
- Update com.nimbusds:nimbus-jose-jwt from 10.9.1 to 10.10
- Update com.authlete:sd-jwt from 1.9 to 1.11
- Update org.springdoc:springdoc-openapi-starter-common from 3.1.1 to 3.2.1
- Update org.springdoc:springdoc-openapi-starter-webmvc-ui from 3.1.1 to 3.2.1
- Update com.tngtech.archunit:archunit-junit5 from 1.5.0 to 1.5.1
- Update com.diffplug.spotless:spotless-maven-plugin from 3.10.2 to 3.12.0
- Update ch.admin.bit.jeap:jeap-spring-boot-parent from 41.37.0 to 41.41.0

## 1.8.11

### Changed

- Upgrade the jEAP Spring Boot parent from 41.36.0 to 41.37.0
- Re-scan the dependency tree and the container image with Snyk: no open high or critical findings. The
  jaxb-core XXE finding SNYK-JAVA-ORGGLASSFISHJAXB-20883142 stays ignored until 2026-11-25: 4.0.9 is still
  the latest jaxb-ri release

## 1.8.10

### Changed

- Upgrade the jEAP Spring Boot parent from 41.34.0 to 41.36.0
- Drop the expired ubi9 base-image curl and libacl Snyk ignores, which no longer match any finding in the
  container scan, and renew the ignore for the unfixed jaxb-core XXE finding
  SNYK-JAVA-ORGGLASSFISHJAXB-20883142: 4.0.9 is still the latest jaxb-ri release

## 1.8.9

### Changed

- Upgrade the jEAP Spring Boot parent from 41.33.0 to 41.34.0

## 1.8.8

### Changed

- Upgrade the jEAP Spring Boot parent from 41.31.0 to 41.33.0

## 1.8.7

### Changed

- Upgrade the jEAP Spring Boot parent from 41.30.0 to 41.31.0

## 1.8.6

### Changed

- Upgrade the jEAP Spring Boot parent from 41.28.0 to 41.30.0 and remove the obsolete Jackson overrides: the parent now
  manages Jackson 2.22.4 / 3.2.4

## 1.8.5

### Changed

- Upgrade the jEAP Spring Boot parent from 41.23.0 to 41.28.0 and remove the obsolete Tomcat and PostgreSQL overrides:
  the parent now manages Tomcat 11.0.27 and PostgreSQL 42.7.14

### Fixed

- Override Jackson to 2.22.4 / 3.2.4 to fix the critical deserialization findings
  SNYK-JAVA-COMFASTERXMLJACKSONCORE-21761837 and SNYK-JAVA-TOOLSJACKSONCORE-21761838

## 1.8.4

### Changed

- Trust statement reads return only the serialized statement (scalar projection) instead of hydrating the full entity
  including the unused jsonb payload, and single-statement lookups no longer run a COUNT query
- V1 trust statement searches return the encoded statements directly in a deterministic order (`ORDER BY ts.id ASC`)
- Read-only single-statement lookups join an existing transaction instead of starting one (`Propagation.SUPPORTS`)

## 1.8.3

### Removed

- Remove alert test invoker (DevOps controller)

## 1.8.2

### Fixed

- Override the embedded Tomcat to 11.0.27 to fix six Snyk findings on Tomcat 11.0.25 (four critical and two high,
  including CVE-2026-101356 and CVE-2026-101296); 11.0.26 was no longer sufficient

## 1.8.1

### Changed

- Upgrade the jEAP Spring Boot parent from 41.22.0 to 41.23.0

## 1.8.0

### Changed

- For wallet compatibility the old trust protocol V1 identity now returns a maximum of 1 valid trust statements.

## 1.7.3

### Fixed

- Override PostgreSQL JDBC driver to 42.7.14 to fix Snyk high severity finding SNYK-JAVA-ORGPOSTGRESQL-20571163 (not
  failing securely / 'failing open')
- Ignore Snyk high severity finding SNYK-JAVA-ORGGLASSFISHJAXB-20883142 (XXE injection); no fixed jaxb-runtime release
  exists yet

## 1.7.2

### Fixed

- Override Tomcat to 11.0.26 to fix Snyk critical severity finding SNYK-JAVA-ORGAPACHETOMCATEMBED-20552494
  (authentication bypass by alternate name)

## 1.7.1

### Changed

- Updated jeap-spring-boot-parent -> 41.14.0 to fix Jackson CVEs (jackson-databind/jackson-core 2.22.3 and 3.2.3)

## 1.7.0

### Added

- Add alert test invoker

## 1.6.11

### Added

- add GitHub action for SBOM generation

## 1.6.10

### Changed

- Updated jeap-spring-boot-parent -> 40.11.0
- Handle page integer overflow on list endpoints
- Update dependencies: jeap-spring-boot-parent 41.3.0, postgres 17.11, spotless-maven-plugin 3.10.2, archunit-junit5
  1.5.0, springdoc 3.1.1

## 1.6.9

### Changed

- Updated jeap-spring-boot-parent -> 40.4.0
- Allow local host:port for identifiers

## 1.6.8

### Changed

- Migrate from deprecated asText()

## 1.6.7

### Changed

- Upgrade jeap-spring-boot-parent -> 40.1.0
- Removed CVE overrides

## 1.6.6

### Changed

- Migrate to Spring Boot 4 (jeap-spring-boot-parent 36.1.1)
- Bump logback override to 1.5.38 (definitive fix for CVE-2026-13006)
- Override tomcat.version to 11.0.23 to resolve CVE-2026-55955 and CVE-2026-53434 (parent's default 11.0.22 was still
  affected); remove now-obsolete Snyk ignores

## 1.6.5

### Changed

- Upgrade Jackson to 2.21.5 to address CVE‑2026‑59889
- Upgrade postgresql to 42.7.12

## 1.6.4

### Changed

- Update maven from 3.9.12 to 3.9.16
- Update postgres from 17.8 to 17.10
- Update org.apache.maven.plugins:maven-surefire-plugin from 3.5.5 to 3.5.6
- Update com.nimbusds:nimbus-jose-jwt from 10.8 to 10.9.1
- Update com.authlete:sd-jwt from 1.7 to 1.9
- Update org.springdoc:springdoc-openapi-starter-common from 2.8.14 to 2.8.17
- Update org.springdoc:springdoc-openapi-starter-webmvc-ui from 2.8.14 to 2.8.17
- Update com.tngtech.archunit:archunit-junit5 from 1.4.1 to 1.4.2
- Update com.diffplug.spotless:spotless-maven-plugin from 3.2.1 to 3.8.0
- Update org.jacoco:jacoco-maven-plugin from 0.8.14 to 0.8.15

## 1.6.3

### Changed

- Update logback to 1.5.36 to fix CVE-2026-13006
- Fix reflected XSS in identity trust statement lookup (CWE-79)

## 1.6.2

### Changed

- Update README.md file

## 1.6.1

### Changed

- Update dependencies to resolve all HIGH and CRITICAL findings

## 1.6.0

### Added

- Adding endpoints and filter trust protocol 2.0 statements

## 1.5.5

### Changed

- Removed support for TrustStatementMetadataV1

## 1.5.4

### Fixed

- Updated jeap-spring-boot-parent to 33.2.0 to resolve tomcat CVEs

## 1.5.3

### Fixed

- Update jeap-spring-boot-parent to 31.4.0 to resolve CVE CVE-2026-22732

## 1.5.2

### Fix

- Increase jeap-spring-boot-parent version to 30.19.0 to resolve CVE GHSA-72hv-8253-57qq

## 1.5.1

### Changed

- Update postgres from 15.15 to 17.8
- Update org.apache.maven.plugins:maven-surefire-plugin from 3.5.4 to 3.5.5
- Update org.bouncycastle:bcpkix-jdk18on from 1.82 to 1.83
- Update com.nimbusds:nimbus-jose-jwt from 10.6 to 10.8
- Update com.diffplug.spotless:spotless-maven-plugin from 3.1.0 to 3.2.1

## 1.5.0

- updated java version to 25 and jeap-spring-boot-parent to 30.16.0

## 1.4.5

### Changed

- updated jeap-spring-boot-parent to 30.15.0
- enabled support for detailed health metrics

## 1.4.4

### Changed

- Update jeap-spring-boot-parent to 30.10.0
- added missing interface identifier to non-compliant-actors API
- Update maven wrapper config

## 1.4.3

### Changed

- Update postgres from 15.14 to 15.15
- Update com.nimbusds:nimbus-jose-jwt from 10.5 to 10.6
- Update com.authlete:sd-jwt from 1.5 to 1.7
- Update org.springdoc:springdoc-openapi-starter-common from 2.8.13 to 2.8.14
- Update org.springdoc:springdoc-openapi-starter-webmvc-ui from 2.8.13 to 2.8.14
- Update com.diffplug.spotless:spotless-maven-plugin from 3.0.0 to 3.1.0
- Update org.jacoco:jacoco-maven-plugin from 0.8.13 to 0.8.14
- Update ch.admin.bit.jeap:jeap-spring-boot-parent from 27.4.1 to 28.3.0

## 1.4.2

### Changed

- Improved Exception Handling
- Upgraded to JEAP 27.4.1

## 1.4.1

### Changed

- Removed @Lob annotation on NonComplianceList since it leads to error "permission denied for large object"

## 1.4.0

### Added

- Added Non-Compliant-Actors API

## 1.3.2

### Changed

- Update maven from 3.9.10 to 3.9.11
- Update maven-wrapper from 3.3.2 to 3.3.4
- Update maven-wrapper from 3.3.2 to 3.3.4
- Update maven-wrapper from 3.3.2 to 3.3.4
- Update postgres from 15.13 to 15.14
- Update org.apache.maven.plugins:maven-compiler-plugin from 3.14.0 to 3.14.1
- Update org.apache.maven.plugins:maven-surefire-plugin from 3.5.2 to 3.5.4
- Update org.apache.tomcat.embed:tomcat-embed-core from 11.0.9 to 11.0.11
- Update org.bouncycastle:bcpkix-jdk18on from 1.81 to 1.82
- Update com.nimbusds:nimbus-jose-jwt from 10.3.1 to 10.5
- Update org.springdoc:springdoc-openapi-starter-common from 2.8.9 to 2.8.13
- Update org.springdoc:springdoc-openapi-starter-webmvc-ui from 2.8.9 to 2.8.13
- Update com.diffplug.spotless:spotless-maven-plugin from 2.45.0 to 3.0.0
- Update ch.admin.bit.jeap:jeap-spring-boot-parent from 26.68.0 to 27.2.0

## 1.3.1

### Changed

- add schema for response of getVcSchemaMethod in VcSchemaV1Controller

## 1.3.0

### Added

- Adding vc schema retrieval endpoint

## 1.2.4

### Changed

- adapted issuance and verification trust statement endpoints to use query param instead of path variable for vc schema
  identifier

## 1.2.3

### Changed

- Update maven from 3.9.9 to 3.9.10
- Update org.apache.tomcat.embed:tomcat-embed-core from 10.1.42 to 11.0.9
- Update org.bouncycastle:bcpkix-jdk18on from 1.80 to 1.81
- Update com.nimbusds:nimbus-jose-jwt from 9.40 to 10.3.1
- Update org.springdoc:springdoc-openapi-starter-common from 2.8.8 to 2.8.9
- Update org.springdoc:springdoc-openapi-starter-webmvc-ui from 2.8.8 to 2.8.9
- Update com.diffplug.spotless:spotless-maven-plugin from 2.44.4 to 2.45.0
- Update ch.admin.bit.jeap:jeap-spring-boot-parent from 26.64.2 to 26.68.0

## 1.2.2

### Changed

- fixed encoding issue in new trust statement REST APIs

## 1.2.1

### Changed

- FeatureFlag `EIDARTFE_671_672_TRUST_PROTOCOL` is now configurable via env variable
  `FEATURES_EIDARTFE_671_672_TRUST_PROTOCOL`
- improved local development database schema initialization

## 1.2.0

### Added

- Added new endpoints for querying trust statements by VCT (TrustStatementIdentityV1,TrustStatementIssuanceV1,
  TrustStatementVerificationV1).
  Previous Metadata V1 endpoint will be removed once mobile wallet is enforcing the new endpoints.

## 1.1.13

### Other

- Update Interface Summaries

## 1.1.12

### Changed

- Downgrade maven-sunfire-plugin due to archunit incompatibility

## 1.1.11

### Changed

- Update maven from 3.9.6 to 3.9.9
- Update postgres from 15.8 to 15.13
- Update org.apache.maven.plugins:maven-compiler-plugin from 3.12.1 to 3.14.0
- Update com.tngtech.archunit:archunit-junit5 from 1.4.0 to 1.4.1
- Update org.flywaydb:flyway-database-postgresql from 10.17.1 to 11.8.2
- Update org.flywaydb:flyway-core from 10.17.1 to 11.8.2
- Update com.h2database:h2 from 2.2.224 to 2.3.232
- Update net.logstash.logback:logstash-logback-encoder from 7.2 to 8.1
- Update org.springdoc:springdoc-openapi-starter-common from 2.8.5 to 2.8.8
- Update org.springdoc:springdoc-openapi-starter-webmvc-ui from 2.8.5 to 2.8.8
- Update org.projectlombok:lombok from 1.18.34 to 1.18.38
- Update org.postgresql:postgresql from 42.7.3 to 42.7.5
- Update ch.admin.bit.jeap:jeap-spring-boot-parent from 26.47.0 to 26.50.1

## 1.1.10

### Changed

- Internal test improvements and dependency updates

## 1.1.9

### Other

- Fixed major or critical sonar issues

## 1.1.8

### Other

- Added spotless plugin

## 1.1.7

### Changed

- internal improvements for local development

## 1.1.6

### Fixed

- Reverted VcType enum sonar issue fix as it was causing issues. Will be done later together with authoring service.

### Changed

- Using noop instead of bcrypt in prometheus password configuration in application.yml

## 1.1.5

### Changed

- Align entrypoint.sh with one from already refactored service. Replace STAGE with MY_SPRING_PROFILES

## 1.1.4

### Changed

- Set version of spring-security-crypto specifically to 6.4.4 to resolve vulnerability CVE-2025-22228

## 1.1.3

### Other Changes

- Refactored code structure to use JEAP, since it is now open-source

## 1.1.2

### Changed

- The data service now only returns active registry entries

## 1.1.1

### Changed

- Update springdoc-openapi-starter-webmvc-ui and springdoc-openapi-starter-common version 2.6.0 to 2.8.5

## 1.1.0

### Added

- Extending prometheus export with metrics for build

## 1.0.0

- Initial Release 
