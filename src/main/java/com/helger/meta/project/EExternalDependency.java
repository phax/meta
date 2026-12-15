/*
 * Copyright (C) 2014-2026 Philip Helger (www.helger.com)
 * philip[at]helger[dot]com
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.helger.meta.project;

import java.lang.reflect.Field;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.Nonempty;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.lang.EnumHelper;
import com.helger.base.version.Version;
import com.helger.collection.commons.CommonsArrayList;
import com.helger.collection.commons.ICommonsList;

/**
 * Externally used dependencies in the latest applicable version per JDK.
 *
 * @author Philip Helger
 */
public enum EExternalDependency
{
  ANGUAS_ACTIVATION ("org.eclipse.angus", "angus-activation", "2.0.3", EJDK.JDK11),
  ANGUS_MAIL ("org.eclipse.angus", "angus-mail", "2.0.5", EJDK.JDK11),

  ANT ("org.apache.ant", "ant", "1.10.18", EJDK.JDK8),
  ANT_APACHE_RESOLVER ("org.apache.ant", "ant-apache-resolver", ANT),
  ANT_TESTUTIL ("org.apache.ant", "ant-testutil", ANT),

  API_GUARDIAN ("org.apiguardian", "apiguardian-api", "1.1.2", EJDK.JDK8),

  ASM ("org.ow2.asm", "asm", "9.11.1", EJDK.JDK8),
  ASM_ANALYSIS ("org.ow2.asm", "asm-analysis", ASM),
  ASM_COMMONS ("org.ow2.asm", "asm-commons", ASM),
  ASM_TREE ("org.ow2.asm", "asm-tree", ASM),

  AWS_LAMBDA_CORE ("com.amazonaws", "aws-lambda-java-core", "1.4.1", EJDK.JDK8),

  AWS_S3 ("software.amazon.awssdk", "s3", "2.61.0", EJDK.JDK8),
  AWS_APACHE5_CLIENT ("software.amazon.awssdk", "apache5-client", AWS_S3),
  AWS_AUTH ("software.amazon.awssdk", "auth", AWS_S3),
  AWS_CLOUDFRONT ("software.amazon.awssdk", "cloudfront", AWS_S3),
  AWS_REGIONS ("software.amazon.awssdk", "regions", AWS_S3),
  AWS_S3_TM ("software.amazon.awssdk", "s3-transfer-manager", AWS_S3),

  BATIK_BRIDGE ("org.apache.xmlgraphics", "batik-bridge", "1.20", EJDK.JDK8),

  BC_MAIL18 ("org.bouncycastle", "bcmail-jdk18on", "1.87", EJDK.JDK8),
  BC_PROV18 ("org.bouncycastle", "bcprov-jdk18on", "1.87", EJDK.JDK8),
  BC_PG18 ("org.bouncycastle", "bcpg-jdk18on", BC_MAIL18),
  BC_JMAIL18 ("org.bouncycastle", "bcjmail-jdk18on", BC_MAIL18),
  BC_PKIX18 ("org.bouncycastle", "bcpkix-jdk18on", BC_MAIL18),
  BC_TLS18 ("org.bouncycastle", "bctls-jdk18on", "1.87", EJDK.JDK8),

  CLASSLOADER_LEAK_PROTECTION ("se.jiderhamn.classloader-leak-prevention",
                               "classloader-leak-prevention-core",
                               "2.7.0",
                               EJDK.JDK8),
  CODEMODEL ("com.sun.codemodel", "codemodel", "2.6", EJDK.JDK8),
  COMMONS_BEANUTILS ("commons-beanutils", "commons-beanutils", "1.11.0", EJDK.JDK8),
  COMMONS_CODEC ("commons-codec", "commons-codec", "1.23.0", EJDK.JDK8),
  COMMONS_COLLECTIONS_3 ("commons-collections", "commons-collections", "3.2.2", EJDK.JDK8),
  COMMONS_COLLECTIONS_4 ("org.apache.commons", "commons-collections4", "4.6.0", EJDK.JDK8),
  COMMONS_COMPRESS ("org.apache.commons", "commons-compress", "1.28.0", EJDK.JDK8),
  COMMONS_DBCP2 ("org.apache.commons", "commons-dbcp2", "2.14.0", EJDK.JDK8),
  COMMONS_EXEC ("org.apache.commons", "commons-exec", "1.6.0", EJDK.JDK8),
  COMMONS_LANG3 ("org.apache.commons", "commons-lang3", "3.22.0", EJDK.JDK8),
  COMMONS_MATH3 ("org.apache.commons", "commons-math3", "3.6.1", EJDK.JDK8),
  COMMONS_NET ("commons-net", "commons-net", "3.13.0", EJDK.JDK8),
  COMMONS_POOL2 ("org.apache.commons", "commons-pool2", "2.13.1", EJDK.JDK8),

  COMMONMARK ("org.commonmark", "commonmark", "0.33.0", EJDK.JDK17),

  CYCLONEDX ("org.cyclonedx", "cyclonedx-maven-plugin", "2.9.3", EJDK.JDK17),

  DNSJAVA ("dnsjava", "dnsjava", "3.7.1", EJDK.JDK8),
  DOCLET ("org.umlgraph", "doclet", "5.1", EJDK.JDK8),
  DOM4J ("org.dom4j", "dom4j", "2.2.0", EJDK.JDK11),
  EASYMOCK ("org.easymock", "easymock", "5.7.0", EJDK.JDK8),

  ECLIPSELINK_ASM ("org.eclipse.persistence", "org.eclipse.persistence.asm", "9.11.0", EJDK.JDK11),

  @VersionMaxExcl ("5.0.0")
  ECLIPSELINK4_CORE ("org.eclipse.persistence", "org.eclipse.persistence.core", "4.0.9", EJDK.JDK11),
  ECLIPSELINK4_JPA ("org.eclipse.persistence", "org.eclipse.persistence.jpa", ECLIPSELINK4_CORE),

  ECLIPSELINK5_CORE ("org.eclipse.persistence", "org.eclipse.persistence.core", "5.0.2", EJDK.JDK17),
  ECLIPSELINK5_JPA ("org.eclipse.persistence", "org.eclipse.persistence.jpa", ECLIPSELINK5_CORE),

  ECLIPSE_JDT_CORE_11 ("org.eclipse.jdt",
                       "org.eclipse.jdt.core",
                       "3.48.0",
                       EJDK.JDK25,
                       ProjectTail.builder ()
                                  .lastPublishedVersion ("3.47.0")
                                  .minJDK (EJDK.JDK17)
                                  .maintained (false)
                                  .build ()),

  ECLIPSE_CORE_CONTENTTYPE2 ("org.eclipse.platform", "org.eclipse.core.contenttype", "3.9.1000", EJDK.JDK17),
  ECLIPSE_CORE_JOBS2 ("org.eclipse.platform", "org.eclipse.core.jobs", "3.15.900", EJDK.JDK17),
  ECLIPSE_CORE_RESOURCES2 ("org.eclipse.platform",
                           "org.eclipse.core.resources",
                           "3.25.0",
                           EJDK.JDK25,
                           ProjectTail.builder ()
                                      .lastPublishedVersion ("3.24.100")
                                      .minJDK (EJDK.JDK17)
                                      .maintained (false)
                                      .build ()),
  ECLIPSE_CORE_RUNTIME2 ("org.eclipse.platform", "org.eclipse.core.runtime", "3.35.100", EJDK.JDK17),
  ECLIPSE_CORE_TEXT ("org.eclipse.platform", "org.eclipse.text", "3.14.900", EJDK.JDK17),
  ECLIPSE_EQUINOX_COMMON2 ("org.eclipse.platform", "org.eclipse.equinox.common", "3.21.100", EJDK.JDK17),

  FAILSAFE ("dev.failsafe", "failsafe", "3.3.2", EJDK.JDK11),
  FELIX ("org.apache.felix", "org.apache.felix.framework", "8.1.0", EJDK.JDK11),
  FLAPDOODLE_MONGO ("de.flapdoodle.embed", "de.flapdoodle.embed.mongo", "5.0.0", EJDK.JDK8),

  FLYWAY13 ("org.flywaydb", "flyway-core", "13.14.0", EJDK.JDK17),
  FLYWAY13_DB2 ("org.flywaydb", "flyway-database-db2", FLYWAY13),
  FLYWAY13_MYSQL ("org.flywaydb", "flyway-mysql", FLYWAY13),
  FLYWAY13_ORACLE ("org.flywaydb", "flyway-database-oracle", FLYWAY13),
  FLYWAY13_POSTGRES ("org.flywaydb", "flyway-database-postgresql", FLYWAY13),
  FLYWAY13_SQLSERVER ("org.flywaydb", "flyway-sqlserver", FLYWAY13),

  FOP ("org.apache.xmlgraphics", "fop", "2.12", EJDK.JDK8),
  FOP_HYPH ("net.sf.offo", "fop-hyph", "2.0", EJDK.JDK8),
  FORBIDDEN_APIS ("de.thetaphi", "forbiddenapis", "3.11", EJDK.JDK8),

  GLASSFISH_JAKARTA_JSON ("org.glassfish", "jakarta.json", "2.0.1", EJDK.JDK17),

  GMAVEN_PLUS ("org.codehaus.gmavenplus", "gmavenplus-plugin", "5.1.0", EJDK.JDK8),

  @VersionMaxExcl ("v20240317")
  GOOGLE_CLOSURE_11 ("com.google.javascript", "closure-compiler", "v20240317", EJDK.JDK11),
  GOOGLE_CLOSURE_21 ("com.google.javascript", "closure-compiler", "v20261209", EJDK.JDK21),

  GOOGLE_PROTOBUF ("com.google.protobuf", "protobuf-java", "4.37.0", EJDK.JDK8),

  H2 ("com.h2database", "h2", "2.5.252", EJDK.JDK11),

  @VersionMaxExcl ("3.0.0")
  HAMCREST_LIBRARY_2 ("org.hamcrest", "hamcrest-library", "2.2", EJDK.JDK8),
  HAMCREST_LIBRARY_3 ("org.hamcrest", "hamcrest-library", "3.0", EJDK.JDK8),

  HTTP_CORE5 ("org.apache.httpcomponents.core5", "httpcore5", "5.5.1", EJDK.JDK8),
  HTTP_CLIENT5 ("org.apache.httpcomponents.client5", "httpclient5", "5.6.6", EJDK.JDK8),

  IBM_JCC ("com.ibm.db2", "jcc", "12.1.5.0_special_89304", EJDK.JDK8),

  // Used by v2 and v3
  JACKSON_ANNOTATIONS ("com.fasterxml.jackson.core", "jackson-annotations", "2.23", EJDK.JDK17),

  @IsBOM
  JACKSON3_BOM ("tools.jackson", "jackson-bom", "3.3.1", EJDK.JDK17),
  JACKSON3_CORE ("tools.jackson.core", "jackson-core", JACKSON3_BOM),
  JACKSON3_DATABIND ("tools.jackson.core", "jackson-databind", JACKSON3_BOM),
  JACKSON3_MODULE_AFTERBURNER ("tools.jackson.module", "jackson-module-afterburner", JACKSON3_BOM),
  JACKSON3_DATAFORMAT_CBOR ("tools.jackson.dataformat", "jackson-dataformat-cbor", JACKSON3_BOM),

  @VersionMaxExcl ("3.0.0")
  JAKARTA_ANNOTATION_API_2 ("jakarta.annotation", "jakarta.annotation-api", "2.1.1", EJDK.JDK11),
  // JakartaEE 11
  JAKARTA_ANNOTATION_API_3 ("jakarta.annotation", "jakarta.annotation-api", "3.0.0", EJDK.JDK11),

  @VersionMaxExcl ("3.2.0")
  JAKARTA_PERSISTENCE ("jakarta.persistence", "jakarta.persistence-api", "3.1.0", EJDK.JDK11),
  JAKARTA_PERSISTENCE_11 ("jakarta.persistence", "jakarta.persistence-api", "3.2.0", EJDK.JDK17),

  // JakartaEE 10
  @VersionMaxExcl ("6.1.0")
  JAKARTA_SERVLET_API_6 ("jakarta.servlet", "jakarta.servlet-api", "6.0.0", EJDK.JDK17),
  // JakartaEE 11
  JAKARTA_SERVLET_API_61 ("jakarta.servlet", "jakarta.servlet-api", "6.1.0", EJDK.JDK21),

  // JakartaEE 10
  @VersionMaxExcl ("4.0.0")
  JAKARTA_JSP_API_31 ("jakarta.servlet.jsp", "jakarta.servlet.jsp-api", "3.1.1", EJDK.JDK17),
  // JakartaEE 11
  JAKARTA_JSP_API_40 ("jakarta.servlet.jsp", "jakarta.servlet.jsp-api", "4.0.0", EJDK.JDK17),

  JAVA_PARSER_CORE ("com.github.javaparser", "javaparser-core", "3.28.2", EJDK.JDK8),

  JAVACC ("net.java.dev.javacc", "javacc", "7.0.13", EJDK.JDK8),
  JAVAX_EL ("org.glassfish", "javax.el", "3.0.0", EJDK.JDK8),

  JAXB4_API ("jakarta.xml.bind", "jakarta.xml.bind-api", "4.0.6", EJDK.JDK11),
  @IsBOM
  JAXB4_BOM ("org.glassfish.jaxb", "jaxb-bom", "4.0.10", EJDK.JDK11),
  JAXB4_CORE ("org.glassfish.jaxb", "jaxb-core", JAXB4_BOM),
  JAXB4_IMPL ("org.glassfish.jaxb", "jaxb-runtime", JAXB4_BOM),

  JAXWS4_API ("jakarta.xml.ws", "jakarta.xml.ws-api", "4.0.3", EJDK.JDK11),

  @IsBOM
  JAXWS4_RI_BOM ("com.sun.xml.ws", "jaxws-ri-bom", "4.0.5", EJDK.JDK11),
  JAXWS4_RT ("com.sun.xml.ws", "jaxws-rt", JAXWS4_RI_BOM),
  JAXWS4_MAVEN_PLUGIN ("com.sun.xml.ws", "jaxws-maven-plugin", JAXWS4_RI_BOM),

  JBIG2_APACHE ("org.apache.pdfbox", "jbig2-imageio", "3.0.5", EJDK.JDK8),
  JEDIS ("redis.clients", "jedis", "8.1.0", EJDK.JDK8),
  JEROMQ ("org.zeromq", "jeromq", "0.6.0", EJDK.JDK8),

  @IsBOM
  @VersionMaxExcl ("4.0.0")
  JERSEY3_BOM ("org.glassfish.jersey", "jersey-bom", "3.1.11", EJDK.JDK11),
  JERSEY3_SERVER ("org.glassfish.jersey.core", "jersey-server", JERSEY3_BOM),
  JERSEY3_COMMON ("org.glassfish.jersey.core", "jersey-common", JERSEY3_BOM),
  JERSEY3_CLIENT ("org.glassfish.jersey.core", "jersey-client", JERSEY3_BOM),
  JERSEY3_HK2 ("org.glassfish.jersey.inject", "jersey-hk2", JERSEY3_BOM),
  JERSEY3_SERVLET ("org.glassfish.jersey.containers", "jersey-container-servlet", JERSEY3_BOM),

  // Jersey 4 for JakartaEE 11 only
  @IsBOM
  JERSEY4_BOM ("org.glassfish.jersey", "jersey-bom", "4.0.2", EJDK.JDK17),
  JERSEY4_SERVER ("org.glassfish.jersey.core", "jersey-server", JERSEY4_BOM),
  JERSEY4_COMMON ("org.glassfish.jersey.core", "jersey-common", JERSEY4_BOM),
  JERSEY4_CLIENT ("org.glassfish.jersey.core", "jersey-client", JERSEY4_BOM),
  JERSEY4_HK2 ("org.glassfish.jersey.inject", "jersey-hk2", JERSEY4_BOM),
  JERSEY4_SERVLET ("org.glassfish.jersey.containers", "jersey-container-servlet", JERSEY4_BOM),

  @IsBOM
  JETTY12_BOM ("org.eclipse.jetty", "jetty-bom", "12.1.16", EJDK.JDK17),
  JETTY12_SERVER ("org.eclipse.jetty", "jetty-server", JETTY12_BOM),
  JETTY12_WEBAPP ("org.eclipse.jetty.ee10", "jetty-ee10-webapp", JETTY12_BOM),
  JETTY12_SERVLET ("org.eclipse.jetty.ee10", "jetty-ee10-servlet", JETTY12_BOM),
  JETTY12_ANNOTATIONS ("org.eclipse.jetty.ee10", "jetty-ee10-annotations", JETTY12_BOM),
  JETTY12_JSP ("org.eclipse.jetty.ee10", "jetty-ee10-apache-jsp", JETTY12_BOM),

  JING ("org.relaxng", "jing", "20241231", EJDK.JDK8),
  TRANG ("org.relaxng", "trang", "20241231", EJDK.JDK8),

  JJWT_IMPL ("io.jsonwebtoken", "jjwt-impl", "0.13.0", EJDK.JDK8),
  JJWT_ORG_JSON ("io.jsonwebtoken", "jjwt-orgjson", JJWT_IMPL),

  JMUSTACHE ("com.samskivert", "jmustache", "1.17", EJDK.JDK17),

  JSCH_FORK ("com.github.mwiede", "jsch", "2.28.9", EJDK.JDK11),

  @IsLegacy (replacedWith = "jakarta.servlet.jsp-api")
  JAVAX_JSP_API ("javax.servlet.jsp", "javax.servlet.jsp-api", "2.3.3", EJDK.JDK8),
  JSPECIFY ("org.jspecify", "jspecify", "1.0.1", EJDK.JDK11),
  // JSR305 ("com.google.code.findbugs", "jsr305", "3.0.2", EJDK.JDK8),
  JTB ("edu.ucla.cs.compilers", "jtb", "1.3.2", EJDK.JDK8),
  JUNIT ("junit", "junit", "4.13.2", EJDK.JDK8),

  JUNIT6 ("org.junit.jupiter", "junit-jupiter", "6.1.3", EJDK.JDK17),
  JUNIT6_JUPITER_API ("org.junit.jupiter", "junit-jupiter-api", JUNIT6),
  JUNIT6_JUPITER_ENGINE ("org.junit.jupiter", "junit-jupiter-engine", JUNIT6),
  JUNIT6_VINTAGE_ENGINE ("org.junit.vintage", "junit-vintage-engine", JUNIT6),
  JUNIT6_PLATFORM_LAUNCHER ("org.junit.platform", "junit-platform-launcher", JUNIT6),

  LITTLEPROXY ("io.github.littleproxy", "littleproxy", "2.12.0", EJDK.JDK11),

  LOGBACK1 ("ch.qos.logback", "logback-classic", "1.6.8", EJDK.JDK11),

  @IsBOM
  LOG4J2_BOM ("org.apache.logging.log4j", "log4j-bom", "2.26.1", EJDK.JDK8),
  LOG4J2_CORE ("org.apache.logging.log4j", "log4j-core", LOG4J2_BOM),
  LOG4J2_API ("org.apache.logging.log4j", "log4j-api", LOG4J2_BOM),
  LOG4J2_SLF4J2_IMPL ("org.apache.logging.log4j", "log4j-slf4j2-impl", LOG4J2_BOM),
  LOG4J2_TO_SLF4J ("org.apache.logging.log4j", "log4j-to-slf4j", LOG4J2_BOM),
  LOG4J2_WEB ("org.apache.logging.log4j", "log4j-web", LOG4J2_BOM),

  @VersionMaxExcl ("10.0.0")
  LUCENE9_CORE ("org.apache.lucene", "lucene-core", "9.12.3", EJDK.JDK11),
  LUCENE9_BACKWARD_CODECS ("org.apache.lucene", "lucene-backward-codecs", LUCENE9_CORE),
  LUCENE9_DEMO ("org.apache.lucene", "lucene-demo", LUCENE9_CORE),
  LUCENE9_GROUPING ("org.apache.lucene", "lucene-grouping", LUCENE9_CORE),
  LUCENE9_QUERYPARSER ("org.apache.lucene", "lucene-queryparser", LUCENE9_CORE),

  LUCENE10_CORE ("org.apache.lucene", "lucene-core", "10.6.1", EJDK.JDK21),
  LUCENE10_BACKWARD_CODECS ("org.apache.lucene", "lucene-backward-codecs", LUCENE10_CORE),
  LUCENE10_DEMO ("org.apache.lucene", "lucene-demo", LUCENE10_CORE),
  LUCENE10_GROUPING ("org.apache.lucene", "lucene-grouping", LUCENE10_CORE),
  LUCENE10_QUERYPARSER ("org.apache.lucene", "lucene-queryparser", LUCENE10_CORE),

  MCP ("io.modelcontextprotocol.sdk", "mcp", "2.2.1", EJDK.JDK17),

  MONGO_DRIVER_REACTIVESTREAMS ("org.mongodb", "mongodb-driver-reactivestreams", "5.17.0", EJDK.JDK8),
  MONGO_DRIVER_SYNC ("org.mongodb", "mongodb-driver-sync", MONGO_DRIVER_REACTIVESTREAMS),

  MSSQL ("com.microsoft.sqlserver", "mssql-jdbc", "13.6.3.jre11", EJDK.JDK11),

  MYSQL ("com.mysql", "mysql-connector-j", "26.10.0", EJDK.JDK11),

  OKHTTP ("com.squareup.okhttp3", "okhttp-jvm", "5.5.1", EJDK.JDK17),

  OPENSEARCH_JAVA ("org.opensearch.client", "opensearch-java", "3.11.0", EJDK.JDK17),

  @IsBOM
  ORACLE_JDBC ("com.oracle.database.jdbc", "ojdbc-bom", "23.26.4.0.0", EJDK.JDK8),
  ORACLE_OJDBC17 ("com.oracle.database.jdbc", "ojdbc17", "23.26.4.0.0", EJDK.JDK17),

  @IsBOM
  OTEL_BOM ("io.opentelemetry", "opentelemetry-bom", "1.69.0", EJDK.JDK17),

  @IsBOM
  OTEL_INSTRUMENTATION_BOM ("io.opentelemetry.instrumentation",
                            "opentelemetry-instrumentation-bom",
                            "2.34.0",
                            EJDK.JDK17),

  PDFBOX ("org.apache.pdfbox", "pdfbox", "3.0.8", EJDK.JDK8),
  PDFBOX_APP ("org.apache.pdfbox", "pdfbox-app", PDFBOX),
  PDFBOX_XMPBOX ("org.apache.pdfbox", "xmpbox", PDFBOX),

  PDFCOMPARE ("de.redsix", "pdfcompare", "1.2.13", EJDK.JDK8),

  PICOCLI ("info.picocli", "picocli", "4.7.7", EJDK.JDK8),

  POI ("org.apache.poi", "poi", "6.0.1", EJDK.JDK17),
  POI_OOXML ("org.apache.poi", "poi-ooxml", POI),
  POI_SCRATCHPAD ("org.apache.poi", "poi-scratchpad", POI),

  POSTGRESQL ("org.postgresql", "postgresql", "42.7.15", EJDK.JDK8),

  QUARTZ ("org.quartz-scheduler", "quartz", "2.5.2", EJDK.JDK11),

  @Deprecated (forRemoval = true)
  RATELIMITJ_INMEMORY ("es.moki.ratelimitj", "ratelimitj-inmemory", "0.7.0", EJDK.JDK8),

  SAXON_13 ("net.sf.saxon", "Saxon-HE", "13.1", EJDK.JDK17),

  SCHXSLT ("name.dmaus.schxslt", "schxslt", "1.10.1", EJDK.JDK8),
  SCHXSLT2 ("name.dmaus.schxslt", "schxslt2", "1.11.4", EJDK.JDK8),

  SENTRY ("io.sentry", "sentry", "8.68.0", EJDK.JDK11),
  SENTRY_LOGBACK ("io.sentry", "sentry-logback", SENTRY),

  SIMPLE_ODF ("org.odftoolkit", "simple-odf", "0.9.0", EJDK.JDK8),

  SLF4J_API ("org.slf4j", "slf4j-api", "2.0.20", EJDK.JDK8),
  SLF4J_SIMPLE ("org.slf4j", "slf4j-simple", SLF4J_API),
  JUL_TO_SLF4J ("org.slf4j", "jul-to-slf4j", SLF4J_API),
  JCL_OVER_SLF4J ("org.slf4j", "jcl-over-slf4j", SLF4J_API),
  LOG4J2_OVER_SLF4J ("org.slf4j", "log4j-over-slf4j", SLF4J_API),

  SLF4J_JDK_PLATFORM_LOGGING ("org.slf4j", "slf4j-jdk-platform-logging", "2.0.20", EJDK.JDK11),

  SNAPPY ("org.iq80.snappy", "snappy", "0.5", EJDK.JDK8),

  SPOTBUGS_ANNOTATIONS ("com.github.spotbugs", "spotbugs-annotations", "4.10.5", EJDK.JDK8),

  // JakartaEE 11
  @IsBOM
  SPRING7_FRAMEWORK_BOM ("org.springframework", "spring-framework-bom", "7.1.0", EJDK.JDK17),

  @IsBOM
  SPRING_BOOT4_DEPENDENCIES ("org.springframework.boot", "spring-boot-dependencies", "4.2.0", EJDK.JDK17),
  SPRING_BOOT4_STARTER ("org.springframework.boot", "spring-boot-starter", SPRING_BOOT4_DEPENDENCIES),
  SPRING_BOOT4_STARTER_ACTUATOR ("org.springframework.boot", "spring-boot-starter-actuator", SPRING_BOOT4_DEPENDENCIES),
  SPRING_BOOT4_STARTER_TEST ("org.springframework.boot", "spring-boot-starter-test", SPRING_BOOT4_DEPENDENCIES),
  SPRING_BOOT4_STARTER_WEB ("org.springframework.boot", "spring-boot-starter-web", SPRING_BOOT4_DEPENDENCIES),
  SPRING_BOOT4_DEVTOOLS ("org.springframework.boot", "spring-boot-devtools", SPRING_BOOT4_DEPENDENCIES),
  SPRING_BOOT4_VALIDATION ("org.springframework.boot", "spring-boot-validation", SPRING_BOOT4_DEPENDENCIES),
  SPRING_BOOT4_WEB_SERVER ("org.springframework.boot", "spring-boot-web-server", SPRING_BOOT4_DEPENDENCIES),

  SSHD_SFTP ("org.apache.sshd", "sshd-sftp", "2.20.1", EJDK.JDK11),

  STAX_EX ("org.jvnet.staxex", "stax-ex", "2.1.0", EJDK.JDK11),

  SPRINGDOC_OPENAPI ("org.springdoc", "springdoc-openapi-starter-webmvc-api", "3.3.0", EJDK.JDK17),
  SWAGGER_ANNOTATIONS ("io.swagger.core.v3", "swagger-annotations-jakarta", "2.2.56", EJDK.JDK17),

  TESTCONTAINERS_LOCALSTACK ("org.testcontainers", "localstack", "1.21.4", EJDK.JDK11),

  THREE_TEN_EXTRA ("org.threeten", "threeten-extra", "1.11.0", EJDK.JDK8),

  @IsLegacy (replacedWith = "jakarta.validation:jakarta.validation-api")
  JAVAX_VALIDATION_API ("javax.validation", "validation-api", "2.0.1.Final", EJDK.JDK8),
  JAKARTA_VALIDATION_API ("jakarta.validation", "jakarta.validation-api", "3.1.1", EJDK.JDK8),

  WSS4J_4 ("org.apache.wss4j", "wss4j-ws-security-dom", "4.0.3", EJDK.JDK17),

  VERAPDF ("org.verapdf", "validation-model-jakarta", "1.30.4", EJDK.JDK17),

  XERCES ("xerces", "xercesImpl", "2.12.2", EJDK.JDK8),

  XMLBEANS ("org.apache.xmlbeans", "xmlbeans", "5.4.1", EJDK.JDK8),

  XMLSEC_4 ("org.apache.santuario", "xmlsec", "4.0.4", EJDK.JDK17),

  XSOM ("com.sun.xsom", "xsom", "20140925", EJDK.JDK8),
  ZXING_CORE ("com.google.zxing", "core", "3.5.4", EJDK.JDK8),
  ZXING_JAVASE ("com.google.zxing", "javase", ZXING_CORE),

  // parent POM dependencies
  PARENT_POM_0 ("com.mycila", "license-maven-plugin", "5.1.2", EJDK.JDK11),
  PARENT_POM_1 ("org.apache.felix", "maven-bundle-plugin", "6.2.0", EJDK.JDK8),
  PARENT_POM_2 ("org.apache.maven.plugins", "maven-acr-plugin", "3.2.0", EJDK.JDK8),
  PARENT_POM_3 ("org.apache.maven.plugins", "maven-antrun-plugin", "3.2.0", EJDK.JDK8),
  PARENT_POM_4 ("org.apache.maven.plugins", "maven-assembly-plugin", "3.8.0", EJDK.JDK8),
  PARENT_POM_5 ("org.apache.maven.plugins", "maven-changes-plugin", "2.12.1", EJDK.JDK8),
  PARENT_POM_6 ("org.apache.maven.plugins", "maven-checkstyle-plugin", "3.6.0", EJDK.JDK8),
  PARENT_POM_7 ("org.apache.maven.plugins", "maven-clean-plugin", "3.5.0", EJDK.JDK8),
  PARENT_POM_8 ("org.apache.maven.plugins", "maven-compiler-plugin", "3.16.0", EJDK.JDK8),
  PARENT_POM_9 ("org.apache.maven.plugins", "maven-dependency-plugin", "3.11.0", EJDK.JDK8),
  PARENT_POM_10 ("org.apache.maven.plugins", "maven-deploy-plugin", "3.2.0", EJDK.JDK8),
  PARENT_POM_11 ("org.apache.maven.plugins", "maven-ear-plugin", "3.4.0", EJDK.JDK8),
  PARENT_POM_12 ("org.apache.maven.plugins", "maven-ejb-plugin", "3.3.0", EJDK.JDK8),
  PARENT_POM_13 ("org.apache.maven.plugins", "maven-enforcer-plugin", "3.7.0", EJDK.JDK8),
  PARENT_POM_14 ("org.apache.maven.plugins", "maven-gpg-plugin", "3.2.8", EJDK.JDK8),
  PARENT_POM_15 ("org.apache.maven.plugins", "maven-install-plugin", "3.2.0", EJDK.JDK8),
  PARENT_POM_16 ("org.apache.maven.plugins", "maven-jar-plugin", "3.5.1", EJDK.JDK8),
  PARENT_POM_17 ("org.apache.maven.plugins", "maven-jarsigner-plugin", "3.1.0", EJDK.JDK8),
  PARENT_POM_18 ("org.apache.maven.plugins", "maven-javadoc-plugin", "3.12.0", EJDK.JDK8),
  PARENT_POM_19 ("org.apache.maven.plugins", "maven-jdeps-plugin", "3.2.0", EJDK.JDK8),
  PARENT_POM_20 ("org.apache.maven.plugins", "maven-jxr-plugin", "3.6.0", EJDK.JDK8),
  PARENT_POM_21 ("org.apache.maven.plugins", "maven-pmd-plugin", "3.28.0", EJDK.JDK8),
  PARENT_POM_22 ("org.apache.maven.plugins", "maven-project-info-reports-plugin", "3.9.0", EJDK.JDK8),
  PARENT_POM_23 ("org.apache.maven.plugins", "maven-rar-plugin", "3.1.0", EJDK.JDK8),
  PARENT_POM_24 ("org.apache.maven.plugins", "maven-release-plugin", "3.3.1", EJDK.JDK8),
  PARENT_POM_25 ("org.apache.maven.plugins", "maven-resources-plugin", "3.5.0", EJDK.JDK8),
  PARENT_POM_26 ("org.apache.maven.plugins", "maven-shade-plugin", "3.6.2", EJDK.JDK8),
  PARENT_POM_27 ("org.apache.maven.plugins", "maven-site-plugin", "3.22.0", EJDK.JDK8),
  PARENT_POM_28 ("org.apache.maven.plugins", "maven-source-plugin", "3.4.0", EJDK.JDK8),
  PARENT_POM_29 ("org.apache.maven.plugins", "maven-surefire-plugin", "3.7.0", EJDK.JDK8),
  PARENT_POM_30 ("org.apache.maven.plugins", "maven-surefire-report-plugin", "3.7.0", EJDK.JDK8),
  PARENT_POM_31 ("org.apache.maven.plugins", "maven-failsafe-plugin", "3.7.0", EJDK.JDK8),
  PARENT_POM_32 ("org.apache.maven.plugins", "maven-war-plugin", "3.5.1", EJDK.JDK8),
  PARENT_POM_33 ("org.codehaus.mojo", "clirr-maven-plugin", "2.9", EJDK.JDK8),
  PARENT_POM_34 ("com.github.spotbugs", "spotbugs-maven-plugin", "4.10.5.0", EJDK.JDK11),
  PARENT_POM_35 ("org.codehaus.mojo", "jdepend-maven-plugin", "2.3.0", EJDK.JDK8),
  PARENT_POM_36 ("org.codehaus.mojo", "taglist-maven-plugin", "3.3.1", EJDK.JDK8),
  PARENT_POM_37 ("org.sonatype.central", "central-publishing-maven-plugin", "0.12.0", EJDK.JDK8),
  JACOCO ("org.jacoco", "jacoco-maven-plugin", "0.8.16", EJDK.JDK8),
  JAXB4_MAVEN_PLUGIN ("org.jvnet.jaxb", "jaxb-maven-plugin", "4.0.16", EJDK.JDK11),
  MAVEN_PLUGIN_PLUGIN ("org.apache.maven.plugins", "maven-plugin-plugin", "3.16.0", EJDK.JDK8),
  OWASP_DEPENDENCY_CHECK ("org.owasp", "dependency-check-maven", "13.1.0", EJDK.JDK11),
  VERSIONS_MAVEN_PLUGIN ("org.codehaus.mojo", "versions-maven-plugin", "2.26.0", EJDK.JDK8);

  private final String m_sGroupID;
  private final String m_sArticfactID;
  private final String m_sVersion;
  private final Version m_aVersion;
  private final EJDK m_eMinJDK;
  private final boolean m_bIsBOM;
  private final boolean m_bIsLegacy;
  private final VersionMaxExcl m_aVersionMax;
  private final ICommonsList <ProjectTail> m_aTails;

  EExternalDependency (@NonNull @Nonempty final String sGroupID,
                       @NonNull @Nonempty final String sArticfactID,
                       @NonNull final EExternalDependency eBase)
  {
    this (sGroupID,
          sArticfactID,
          eBase.getLastPublishedVersionString (),
          eBase.getMinimumJDKVersion (),
          eBase.getVersionMaxExcl (),
          eBase.getAllTails ());
  }

  /**
   * Constructor
   *
   * @param sGroupID
   *        Maven group ID
   * @param sArticfactID
   *        Maven artifact ID
   * @param sVersion
   *        The last published version (the tip)
   * @param eMinJDK
   *        The minimum JDK version required by the tip
   * @param aTails
   *        The tail trains of this dependency: older versions that still work with an older JDK
   *        than the tip. Dependencies based on this one inherit these tails.
   */
  EExternalDependency (@NonNull @Nonempty final String sGroupID,
                       @NonNull @Nonempty final String sArticfactID,
                       @NonNull @Nonempty final String sVersion,
                       @NonNull final EJDK eMinJDK,
                       @NonNull final ProjectTail... aTails)
  {
    this (sGroupID, sArticfactID, sVersion, eMinJDK, null, new CommonsArrayList <> (aTails));
  }

  @Nullable
  private static <T> T _nonNull (@Nullable final T a, @Nullable final T b)
  {
    return a != null ? a : b;
  }

  EExternalDependency (@NonNull @Nonempty final String sGroupID,
                       @NonNull @Nonempty final String sArticfactID,
                       @NonNull @Nonempty final String sVersion,
                       @NonNull final EJDK eMinJDK,
                       @Nullable final VersionMaxExcl aVersionMaxParent,
                       @NonNull final List <ProjectTail> aTails)
  {
    m_sGroupID = sGroupID;
    m_sArticfactID = sArticfactID;
    m_sVersion = sVersion;
    m_aVersion = Version.parse (sVersion);
    m_eMinJDK = eMinJDK;
    try
    {
      final Field aField = EExternalDependency.class.getField (name ());
      m_bIsBOM = aField.isAnnotationPresent (IsBOM.class);
      m_bIsLegacy = aField.isAnnotationPresent (IsLegacy.class);
      m_aVersionMax = _nonNull (aField.getAnnotation (VersionMaxExcl.class), aVersionMaxParent);
    }
    catch (final Exception ex)
    {
      throw new IllegalStateException (ex);
    }
    m_aTails = new CommonsArrayList <> (aTails);
    for (final ProjectTail aTail : m_aTails)
      if (!aTail.getLastPublishedVersion ().isLT (m_aVersion))
        throw new IllegalStateException (name () +
                                         ": tail version " +
                                         aTail.lastPublishedVersionString () +
                                         " must be lower than the tip version " +
                                         sVersion);
  }

  @NonNull
  @Nonempty
  public String getGroupID ()
  {
    return m_sGroupID;
  }

  public boolean hasGroupID (@Nullable final String sGroupID)
  {
    return getGroupID ().equals (sGroupID);
  }

  @NonNull
  @Nonempty
  public String getArtifactID ()
  {
    return m_sArticfactID;
  }

  public boolean hasArtifactID (@Nullable final String sGroupID)
  {
    return getArtifactID ().equals (sGroupID);
  }

  @NonNull
  public Version getLastPublishedVersion ()
  {
    return m_aVersion;
  }

  @NonNull
  @Nonempty
  public String getLastPublishedVersionString ()
  {
    return m_sVersion;
  }

  @Nullable
  public VersionMaxExcl getVersionMaxExcl ()
  {
    return m_aVersionMax;
  }

  @Nullable
  public String getMaxVersionString ()
  {
    return m_aVersionMax == null ? null : m_aVersionMax.value ();
  }

  @NonNull
  @Nonempty
  public String getDisplayName ()
  {
    return m_sGroupID + "::" + m_sArticfactID;
  }

  @NonNull
  @Nonempty
  public String getDisplayNameWithVersion ()
  {
    return getDisplayName () + "::" + m_sVersion;
  }

  @NonNull
  public EJDK getMinimumJDKVersion ()
  {
    return m_eMinJDK;
  }

  /**
   * @return All tail trains of this dependency, in the order in which they were declared. Never
   *         <code>null</code> but maybe empty.
   * @see ProjectTail
   */
  @NonNull
  @ReturnsMutableCopy
  public ICommonsList <ProjectTail> getAllTails ()
  {
    return m_aTails.getClone ();
  }

  /**
   * @return <code>true</code> if this dependency has at least one tail train, <code>false</code> if
   *         not.
   */
  public boolean hasTails ()
  {
    return m_aTails.isNotEmpty ();
  }

  /**
   * Get the newest version of this dependency that can be used with the provided JDK. That is the
   * last published version (the tip) if its JDK requirement is fulfilled, otherwise the newest
   * compatible tail train.
   *
   * @param eForJDK
   *        The JDK version of the using project. May not be <code>null</code>.
   * @return <code>null</code> if neither the tip nor any tail train can be used with the provided
   *         JDK.
   */
  @Nullable
  public String getLatestVersionStringForJDK (@NonNull final EJDK eForJDK)
  {
    ValueEnforcer.notNull (eForJDK, "ForJDK");

    if (m_eMinJDK.isCompatibleToRuntimeVersion (eForJDK))
      return m_sVersion;

    ProjectTail aBest = null;
    for (final ProjectTail aTail : m_aTails)
      if (aTail.minimumJDKVersion ().isCompatibleToRuntimeVersion (eForJDK) &&
          (aBest == null || aBest.getLastPublishedVersion ().isLT (aTail.getLastPublishedVersion ())))
        aBest = aTail;
    return aBest == null ? null : aBest.lastPublishedVersionString ();
  }

  /**
   * Get the newest version of this dependency that can be used with the provided JDK.
   *
   * @param eForJDK
   *        The JDK version of the using project. May not be <code>null</code>.
   * @return <code>null</code> if neither the tip nor any tail train can be used with the provided
   *         JDK.
   * @see #getLatestVersionStringForJDK(EJDK)
   */
  @Nullable
  public Version getLatestVersionForJDK (@NonNull final EJDK eForJDK)
  {
    final String ret = getLatestVersionStringForJDK (eForJDK);
    return ret == null ? null : Version.parse (ret);
  }

  @Nullable
  public EExternalDependency getReplacement (@NonNull final EJDK eForJDK)
  {
    ValueEnforcer.notNull (eForJDK, "ForJDK");
    switch (this)
    {
      // case JAXB_IMPL_SUN:
      // return JAXB_CORE;
      // case JAXB_JXC_SUN:
      // return JAXB_JXC;
      // case JAXB_XJC_SUN:
      // return JAXB_XJC;
      // case JAVAX_JSP_API:
      // return JAKARTA_JSP_API_2;
      // case JAXWS_MAVEN_PLUGIN_OLD:
      // return JAXWS_MAVEN_PLUGIN;
    }
    return null;
  }

  public boolean isDeprecatedForJDK (@NonNull final EJDK eForJDK)
  {
    return getReplacement (eForJDK) != null;
  }

  public boolean isBOM ()
  {
    return m_bIsBOM;
  }

  public boolean isLegacy ()
  {
    return m_bIsLegacy;
  }

  @Nullable
  public static List <EExternalDependency> findAll (@Nullable final String sGroupID, @Nullable final String sArtifactID)
  {
    final List <EExternalDependency> ret = findAll (x -> x.hasGroupID (sGroupID) && x.hasArtifactID (sArtifactID));
    // Sort by JDK descending
    ret.sort (Comparator.comparingInt ((final EExternalDependency e) -> e.getMinimumJDKVersion ().getMajor ())
                        .reversed ());
    return ret;
  }

  @Nullable
  public static List <EExternalDependency> findAll (@NonNull final Predicate <EExternalDependency> aFilter)
  {
    return EnumHelper.getAll (EExternalDependency.class, aFilter);
  }
}
