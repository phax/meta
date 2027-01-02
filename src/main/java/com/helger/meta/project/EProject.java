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

import java.io.File;
import java.lang.reflect.Field;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.Nonempty;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.base.version.Version;
import com.helger.collection.commons.CommonsArrayList;
import com.helger.collection.commons.ICommonsList;

/**
 * Defines all the active projects.
 *
 * @author Philip Helger
 */
public enum EProject implements IProject
{
  PH_PARENT_POM (null,
                 EProjectOwner.PROJECT_OWNER_PHAX,
                 "parent-pom",
                 "ph-parent-pom",
                 EProjectType.MAVEN_POM,
                 EHasPages.FALSE,
                 EHasWiki.FALSE,
                 "3.2.0",
                 EJDK.JDK17,
                 // Branch "v2.x"
                 ProjectTail.builder ().lastPublishedVersion ("2.1.4").minJDK (EJDK.JDK11).build (),
                 // Branch "v1.x"
                 ProjectTail.builder ().lastPublishedVersion ("1.12.0").minJDK (EJDK.JDK8).build ()),
  PH_FORBIDDEN_APIS (null,
                     EProjectOwner.PROJECT_OWNER_PHAX,
                     "ph-forbidden-apis",
                     "ph-forbidden-apis",
                     EProjectType.RESOURCES_ONLY,
                     EHasPages.FALSE,
                     EHasWiki.FALSE,
                     "1.1.2",
                     EJDK.JDK8),

  PH_ISORELAX (null,
               EProjectOwner.PROJECT_OWNER_PHAX,
               "ph-isorelax",
               "ph-isorelax",
               EProjectType.JAVA_LIBRARY,
               EHasPages.FALSE,
               EHasWiki.FALSE,
               "1.1.1",
               EJDK.JDK8),

  PH_XML_PARSER_PARENT_POM (null,
                            EProjectOwner.PROJECT_OWNER_PHAX_SANDBOX,
                            "ph-xml-parser-parent-pom",
                            "ph-xml-parser",
                            EProjectType.MAVEN_POM,
                            EHasPages.FALSE,
                            EHasWiki.FALSE,
                            "0.9.0",
                            EJDK.JDK21),
  PH_XML_PARSER_BOM (PH_XML_PARSER_PARENT_POM, "ph-xml-parser-bom", EProjectType.MAVEN_POM),
  PH_XML_PARSER_CORE (PH_XML_PARSER_PARENT_POM, "ph-xml-parser-core", EProjectType.JAVA_LIBRARY),
  PH_XML_PARSER_DOM (PH_XML_PARSER_PARENT_POM, "ph-xml-parser-dom", EProjectType.JAVA_LIBRARY),
  PH_XML_PARSER_STAX (PH_XML_PARSER_PARENT_POM, "ph-xml-parser-stax", EProjectType.JAVA_LIBRARY),
  PH_XML_PARSER_JAXP_SERVICES (PH_XML_PARSER_PARENT_POM, "ph-xml-parser-jaxp-services", EProjectType.RESOURCES_ONLY),
  @IsExcludedFromBOM
  PH_XML_PARSER_CONFORMANCE (PH_XML_PARSER_PARENT_POM, "ph-xml-parser-conformance", EProjectType.JAVA_LIBRARY),
  @IsExcludedFromBOM
  PH_XML_PARSER_FUZZ (PH_XML_PARSER_PARENT_POM, "ph-xml-parser-fuzz", EProjectType.JAVA_LIBRARY),

  PH_COMMONS_PARENT_POM (null,
                         EProjectOwner.PROJECT_OWNER_PHAX,
                         "ph-commons-parent-pom",
                         "ph-commons",
                         EProjectType.MAVEN_POM,
                         EHasPages.FALSE,
                         EHasWiki.TRUE,
                         "12.9.4",
                         EJDK.JDK17,
                         // Branch "v11"
                         ProjectTail.builder ().lastPublishedVersion ("11.2.7").minJDK (EJDK.JDK11).build (),
                         // Branch "10.x"
                         ProjectTail.builder ()
                                    .lastPublishedVersion ("10.2.5")
                                    .minJDK (EJDK.JDK8)
                                    .maintained (false)
                                    .build ()),
  PH_COMMONS_BOM (PH_COMMONS_PARENT_POM, "ph-commons-bom", EProjectType.MAVEN_POM),
  PH_ANNOTATIONS (PH_COMMONS_PARENT_POM, "ph-annotations", EProjectType.JAVA_LIBRARY),
  PH_BASE (PH_COMMONS_PARENT_POM, "ph-base", EProjectType.JAVA_LIBRARY),
  PH_BC (PH_COMMONS_PARENT_POM, "ph-bc", EProjectType.JAVA_LIBRARY),
  PH_CACHE (PH_COMMONS_PARENT_POM, "ph-cache", EProjectType.JAVA_LIBRARY),
  PH_CLI (PH_COMMONS_PARENT_POM, "ph-cli", EProjectType.JAVA_LIBRARY),
  PH_COLLECTION (PH_COMMONS_PARENT_POM, "ph-collection", EProjectType.JAVA_LIBRARY),
  PH_COMMONS (PH_COMMONS_PARENT_POM, "ph-commons", EProjectType.JAVA_LIBRARY),
  PH_CONFIG (PH_COMMONS_PARENT_POM, "ph-config", EProjectType.JAVA_LIBRARY),
  PH_CONFIG_JSON (PH_COMMONS_PARENT_POM, "ph-config-json", EProjectType.JAVA_LIBRARY),
  PH_CSV (PH_COMMONS_PARENT_POM, "ph-csv", EProjectType.JAVA_LIBRARY),
  PH_DAO (PH_COMMONS_PARENT_POM, "ph-dao", EProjectType.JAVA_LIBRARY),
  PH_DATETIME (PH_COMMONS_PARENT_POM, "ph-datetime", EProjectType.JAVA_LIBRARY),
  PH_DIAGNOSTICS (PH_COMMONS_PARENT_POM, "ph-diagnostics", EProjectType.JAVA_LIBRARY),
  PH_GRAPH (PH_COMMONS_PARENT_POM, "ph-graph", EProjectType.JAVA_LIBRARY),
  PH_HTTP (PH_COMMONS_PARENT_POM, "ph-http", EProjectType.JAVA_LIBRARY),
  PH_IO (PH_COMMONS_PARENT_POM, "ph-io", EProjectType.JAVA_LIBRARY),
  PH_JAXB (PH_COMMONS_PARENT_POM, "ph-jaxb", EProjectType.JAVA_LIBRARY),
  PH_JAXB_ADAPTER (PH_COMMONS_PARENT_POM, "ph-jaxb-adapter", EProjectType.JAVA_LIBRARY),
  PH_JSON (PH_COMMONS_PARENT_POM, "ph-json", EProjectType.JAVA_LIBRARY),
  PH_MATRIX (PH_COMMONS_PARENT_POM, "ph-matrix", EProjectType.JAVA_LIBRARY),
  PH_MIME (PH_COMMONS_PARENT_POM, "ph-mime", EProjectType.JAVA_LIBRARY),
  PH_SCOPES (PH_COMMONS_PARENT_POM, "ph-scopes", EProjectType.JAVA_LIBRARY),
  PH_SECURITY (PH_COMMONS_PARENT_POM, "ph-security", EProjectType.JAVA_LIBRARY),
  PH_SETTINGS (PH_COMMONS_PARENT_POM, "ph-settings", EProjectType.JAVA_LIBRARY),
  PH_STATISTICS (PH_COMMONS_PARENT_POM, "ph-statistics", EProjectType.JAVA_LIBRARY),
  PH_TEXT (PH_COMMONS_PARENT_POM, "ph-text", EProjectType.JAVA_LIBRARY),
  PH_TREE (PH_COMMONS_PARENT_POM, "ph-tree", EProjectType.JAVA_LIBRARY),
  PH_TYPECONVERT (PH_COMMONS_PARENT_POM, "ph-typeconvert", EProjectType.JAVA_LIBRARY),
  PH_UNITTEST_PROPERTY (PH_COMMONS_PARENT_POM, "ph-unittest-property", EProjectType.JAVA_LIBRARY),
  PH_UNITTEST_SUPPORT (PH_COMMONS_PARENT_POM, "ph-unittest-support", EProjectType.JAVA_LIBRARY),
  PH_UNITTEST_SUPPORT_EXT (PH_COMMONS_PARENT_POM, "ph-unittest-support-ext", EProjectType.JAVA_LIBRARY),
  PH_URL (PH_COMMONS_PARENT_POM, "ph-url", EProjectType.JAVA_LIBRARY),
  PH_WSCLIENT (PH_COMMONS_PARENT_POM, "ph-wsclient", EProjectType.JAVA_LIBRARY),
  PH_XML (PH_COMMONS_PARENT_POM, "ph-xml", EProjectType.JAVA_LIBRARY),

  PH_NSS (null,
          EProjectOwner.PROJECT_OWNER_PHAX,
          "ph-nss",
          "ph-nss",
          EProjectType.JAVA_LIBRARY,
          EHasPages.FALSE,
          EHasWiki.FALSE,
          "1.0.2",
          EJDK.JDK17),

  PH_TELEMETRY_PARENT_POM (null,
                           EProjectOwner.PROJECT_OWNER_PHAX,
                           "ph-telemetry-parent-pom",
                           "ph-telemetry",
                           EProjectType.MAVEN_POM,
                           EHasPages.FALSE,
                           EHasWiki.FALSE,
                           "1.1.3",
                           EJDK.JDK17),
  PH_TELEMETRY_BOM (PH_TELEMETRY_PARENT_POM, "ph-telemetry-bom", EProjectType.MAVEN_POM),
  PH_TELEMETRY (PH_TELEMETRY_PARENT_POM, "ph-telemetry", EProjectType.JAVA_LIBRARY),
  PH_TELEMETRY_JFR (PH_TELEMETRY_PARENT_POM, "ph-telemetry-jfr", EProjectType.JAVA_LIBRARY),
  PH_TELEMETRY_OTEL (PH_TELEMETRY_PARENT_POM, "ph-telemetry-otel", EProjectType.JAVA_LIBRARY),

  @HasNoBOM
  JCODEMODEL_PARENT_POM (null,
                         EProjectOwner.PROJECT_OWNER_PHAX,
                         "jcodemodel-parent-pom",
                         "jcodemodel",
                         EProjectType.MAVEN_POM,
                         EHasPages.TRUE,
                         EHasWiki.TRUE,
                         "4.4.1",
                         EJDK.JDK17),
  JCODEMODEL (JCODEMODEL_PARENT_POM, "jcodemodel", EProjectType.JAVA_LIBRARY),
  JCODEMODEL_MAVEN_PLUGIN (JCODEMODEL_PARENT_POM, "jcodemodel-maven-plugin", "plugin", EProjectType.MAVEN_POM),
  JCODEMODEL_EXAMPLES (JCODEMODEL_PARENT_POM, "jcodemodel-examples", "examples", EProjectType.MAVEN_POM),
  @IsExcludedFromBOM
  JCODEMODEL_TESTS (JCODEMODEL_PARENT_POM, "jcodemodel-tests", "jcodemodeltests", EProjectType.JAVA_LIBRARY),

  PH_XSDS_PARENT_POM (null,
                      EProjectOwner.PROJECT_OWNER_PHAX,
                      "ph-xsds-parent-pom",
                      "ph-xsds",
                      EProjectType.MAVEN_POM,
                      EHasPages.FALSE,
                      EHasWiki.FALSE,
                      "4.1.2",
                      EJDK.JDK17),
  PH_XSDS_BOM (PH_XSDS_PARENT_POM, "ph-xsds-bom", EProjectType.MAVEN_POM),
  PH_XSDS_XML (PH_XSDS_PARENT_POM, "ph-xsds-xml", EProjectType.JAVA_LIBRARY),
  PH_XSDS_XLINK (PH_XSDS_PARENT_POM, "ph-xsds-xlink", EProjectType.JAVA_LIBRARY),
  PH_XSDS_XMLDSIG (PH_XSDS_PARENT_POM, "ph-xsds-xmldsig", EProjectType.JAVA_LIBRARY),
  PH_XSDS_XMLDSIG11 (PH_XSDS_PARENT_POM, "ph-xsds-xmldsig11", EProjectType.JAVA_LIBRARY),
  PH_XSDS_XMLENC (PH_XSDS_PARENT_POM, "ph-xsds-xmlenc", EProjectType.JAVA_LIBRARY),
  PH_XSDS_XMLENC11 (PH_XSDS_PARENT_POM, "ph-xsds-xmlenc11", EProjectType.JAVA_LIBRARY),
  PH_XSDS_XADES132 (PH_XSDS_PARENT_POM, "ph-xsds-xades132", EProjectType.JAVA_LIBRARY),
  PH_XSDS_XADES141 (PH_XSDS_PARENT_POM, "ph-xsds-xades141", EProjectType.JAVA_LIBRARY),
  PH_XSDS_CCTS_CCT_SCHEMAMODULE (PH_XSDS_PARENT_POM, "ph-xsds-ccts-cct-schemamodule", EProjectType.JAVA_LIBRARY),
  PH_XSDS_WSADDR (PH_XSDS_PARENT_POM, "ph-xsds-wsaddr", EProjectType.JAVA_LIBRARY),
  PH_XSDS_BDXR_SMP1 (PH_XSDS_PARENT_POM, "ph-xsds-bdxr-smp1", EProjectType.JAVA_LIBRARY),
  PH_XSDS_BDXR_SMP2 (PH_XSDS_PARENT_POM, "ph-xsds-bdxr-smp2", EProjectType.JAVA_LIBRARY),

  JCREPDL (null,
           EProjectOwner.PROJECT_OWNER_PHAX,
           "jcrepdl",
           "jcrepdl",
           EProjectType.JAVA_LIBRARY,
           EHasPages.FALSE,
           EHasWiki.FALSE,
           "1.0.0",
           EJDK.JDK17),
  PH_JAXB_PLUGIN (null,
                  EProjectOwner.PROJECT_OWNER_PHAX,
                  "ph-jaxb-plugin",
                  "ph-jaxb-plugin",
                  EProjectType.OTHER_PLUGIN,
                  EHasPages.FALSE,
                  EHasWiki.FALSE,
                  "5.1.3",
                  EJDK.JDK17),
  PH_WSIMPORT_PLUGIN (null,
                      EProjectOwner.PROJECT_OWNER_PHAX,
                      "ph-wsimport-plugin",
                      "ph-wsimport-plugin",
                      EProjectType.OTHER_PLUGIN,
                      EHasPages.FALSE,
                      EHasWiki.FALSE,
                      "5.0.0",
                      EJDK.JDK17),

  META (null,
        EProjectOwner.PROJECT_OWNER_PHAX,
        "meta",
        "meta",
        EProjectType.JAVA_APPLICATION,
        EHasPages.FALSE,
        EHasWiki.FALSE,
        null,
        EJDK.JDK25),
  PGCC (null,
        EProjectOwner.PROJECT_OWNER_PHAX,
        "parser-generator-cc",
        "ParserGeneratorCC",
        EProjectType.JAVA_LIBRARY,
        EHasPages.FALSE,
        EHasWiki.FALSE,
        "3.0.0",
        EJDK.JDK17),

  PH_FONTS_PARENT_POM (null,
                       EProjectOwner.PROJECT_OWNER_PHAX,
                       "ph-fonts-parent-pom",
                       "ph-fonts",
                       EProjectType.MAVEN_POM,
                       EHasPages.FALSE,
                       EHasWiki.FALSE,
                       "6.1.1",
                       EJDK.JDK17),
  PH_FONTS_BOM (PH_FONTS_PARENT_POM, "ph-fonts-bom", EProjectType.MAVEN_POM),
  PH_FONTS_API (PH_FONTS_PARENT_POM, "ph-fonts-api", EProjectType.JAVA_LIBRARY),
  PH_FONTS_TEST (PH_FONTS_PARENT_POM, "ph-fonts-test", EProjectType.JAVA_LIBRARY),
  PH_FONTS_ALEGREYA_SANS (PH_FONTS_PARENT_POM, "ph-fonts-alegreya-sans", EProjectType.JAVA_LIBRARY),
  PH_FONTS_ANAHEIM (PH_FONTS_PARENT_POM, "ph-fonts-anaheim", EProjectType.JAVA_LIBRARY),
  PH_FONTS_EXO2 (PH_FONTS_PARENT_POM, "ph-fonts-exo2", EProjectType.JAVA_LIBRARY),
  PH_FONTS_KURINTO_MONO (PH_FONTS_PARENT_POM, "ph-fonts-kurinto-mono", EProjectType.JAVA_LIBRARY),
  PH_FONTS_KURINTO_SANS (PH_FONTS_PARENT_POM, "ph-fonts-kurinto-sans", EProjectType.JAVA_LIBRARY),
  PH_FONTS_LATO2 (PH_FONTS_PARENT_POM, "ph-fonts-lato2", EProjectType.JAVA_LIBRARY),
  PH_FONTS_MARKAZI (PH_FONTS_PARENT_POM, "ph-fonts-markazi", EProjectType.JAVA_LIBRARY),
  PH_FONTS_NOTO_SANS_HK (PH_FONTS_PARENT_POM, "ph-fonts-noto-sans-hk", EProjectType.JAVA_LIBRARY),
  PH_FONTS_NOTO_SANS_SC (PH_FONTS_PARENT_POM, "ph-fonts-noto-sans-sc", EProjectType.JAVA_LIBRARY),
  PH_FONTS_NOTO_SANS_TC (PH_FONTS_PARENT_POM, "ph-fonts-noto-sans-tc", EProjectType.JAVA_LIBRARY),
  PH_FONTS_OPEN_SANS (PH_FONTS_PARENT_POM, "ph-fonts-open-sans", EProjectType.JAVA_LIBRARY),
  PH_FONTS_ROBOTO (PH_FONTS_PARENT_POM, "ph-fonts-roboto", EProjectType.JAVA_LIBRARY),
  PH_FONTS_SOURCE_SANS_PRO (PH_FONTS_PARENT_POM, "ph-fonts-source-sans-pro", EProjectType.JAVA_LIBRARY),
  PH_FONTS_SOURCE_SANS3 (PH_FONTS_PARENT_POM, "ph-fonts-source-sans3", EProjectType.JAVA_LIBRARY),

  PH_PDF_LAYOUT_PARENT_POM (null,
                            EProjectOwner.PROJECT_OWNER_PHAX,
                            "ph-pdf-layout-parent-pom",
                            "ph-pdf-layout",
                            EProjectType.MAVEN_POM,
                            EHasPages.FALSE,
                            EHasWiki.FALSE,
                            "8.5.0",
                            EJDK.JDK17),
  PH_PDF_LAYOUT_BOM (PH_PDF_LAYOUT_PARENT_POM, "ph-pdf-layout-bom", EProjectType.MAVEN_POM),
  PH_PDF_LAYOUT (PH_PDF_LAYOUT_PARENT_POM, "ph-pdf-layout", EProjectType.JAVA_LIBRARY),
  PH_PDF_LAYOUT_RICHTEXT (PH_PDF_LAYOUT_PARENT_POM, "ph-pdf-layout-richtext", EProjectType.JAVA_LIBRARY),
  PH_PDF_LAYOUT_SCRIPT (PH_PDF_LAYOUT_PARENT_POM, "ph-pdf-layout-script", EProjectType.JAVA_LIBRARY),

  PH_POI (null,
          EProjectOwner.PROJECT_OWNER_PHAX,
          "ph-poi",
          "ph-poi",
          EProjectType.JAVA_LIBRARY,
          EHasPages.FALSE,
          EHasWiki.FALSE,
          "7.2.0",
          EJDK.JDK17),

  PH_TOTP_PARENT_POM (null,
                      EProjectOwner.PROJECT_OWNER_PHAX,
                      "ph-totp-parent-pom",
                      "ph-totp",
                      EProjectType.MAVEN_POM,
                      EHasPages.FALSE,
                      EHasWiki.FALSE,
                      "2.1.2",
                      EJDK.JDK17),
  PH_TOTP_BOM (PH_TOTP_PARENT_POM, "ph-totp-bom", EProjectType.MAVEN_POM),
  PH_TOTP (PH_TOTP_PARENT_POM, "ph-totp", EProjectType.JAVA_LIBRARY),
  PH_TOTP_QRCODE (PH_TOTP_PARENT_POM, "ph-totp-qrcode", EProjectType.JAVA_LIBRARY),

  PH_XMLDSIG (null,
              EProjectOwner.PROJECT_OWNER_PHAX,
              "ph-xmldsig",
              "ph-xmldsig",
              EProjectType.JAVA_LIBRARY,
              EHasPages.FALSE,
              EHasWiki.FALSE,
              "6.1.0",
              EJDK.JDK17),

  @HasNoBOM
  PH_CODELISTS_PARENT_POM (null,
                           EProjectOwner.PROJECT_OWNER_PHAX,
                           "ph-codelists-parent-pom",
                           "ph-codelists",
                           EProjectType.MAVEN_POM,
                           EHasPages.FALSE,
                           EHasWiki.FALSE,
                           "1.0.0",
                           EJDK.JDK17),
  PH_CODELISTS_UNIT (PH_CODELISTS_PARENT_POM, "ph-codelists-unit", EProjectType.JAVA_LIBRARY),

  PH_ASIC (null,
           EProjectOwner.PROJECT_OWNER_PHAX,
           "ph-asic",
           "ph-asic",
           EProjectType.JAVA_LIBRARY,
           EHasPages.FALSE,
           EHasWiki.FALSE,
           "4.1.1",
           EJDK.JDK17),
  PH_FATTURAPA (null,
                EProjectOwner.PROJECT_OWNER_PHAX,
                "ph-fatturapa",
                "ph-fatturapa",
                EProjectType.JAVA_LIBRARY,
                EHasPages.FALSE,
                EHasWiki.FALSE,
                "3.1.2",
                EJDK.JDK17),
  PH_GENERICODE (null,
                 EProjectOwner.PROJECT_OWNER_PHAX,
                 "ph-genericode",
                 "ph-genericode",
                 EProjectType.JAVA_LIBRARY,
                 EHasPages.FALSE,
                 EHasWiki.FALSE,
                 "8.1.0",
                 EJDK.JDK17),
  PH_REGREP (null,
             EProjectOwner.PROJECT_OWNER_PHAX,
             "ph-regrep",
             "ph-regrep",
             EProjectType.JAVA_LIBRARY,
             EHasPages.FALSE,
             EHasWiki.FALSE,
             "4.1.0",
             EJDK.JDK17),
  PH_SBDH (null,
           EProjectOwner.PROJECT_OWNER_PHAX,
           "ph-sbdh",
           "ph-sbdh",
           EProjectType.JAVA_LIBRARY,
           EHasPages.FALSE,
           EHasWiki.FALSE,
           "6.1.0",
           EJDK.JDK17),
  PH_XHE (null,
          EProjectOwner.PROJECT_OWNER_PHAX,
          "ph-xhe",
          "ph-xhe",
          EProjectType.JAVA_LIBRARY,
          EHasPages.FALSE,
          EHasWiki.FALSE,
          "5.1.0",
          EJDK.JDK17),
  PH_EBINTERFACE (null,
                  EProjectOwner.PROJECT_OWNER_PHAX,
                  "ph-ebinterface",
                  "ph-ebinterface",
                  EProjectType.JAVA_LIBRARY,
                  EHasPages.FALSE,
                  EHasWiki.TRUE,
                  "8.2.0",
                  EJDK.JDK17),

  PH_CII_PARENT_POM (null,
                     EProjectOwner.PROJECT_OWNER_PHAX,
                     "ph-cii-parent-pom",
                     "ph-cii",
                     EProjectType.MAVEN_POM,
                     EHasPages.FALSE,
                     EHasWiki.FALSE,
                     "4.1.4",
                     EJDK.JDK17),
  PH_CII_BOM (PH_CII_PARENT_POM, "ph-cii-bom", EProjectType.MAVEN_POM),
  PH_CII_TESTFILES (PH_CII_PARENT_POM, "ph-cii-testfiles", EProjectType.JAVA_LIBRARY),
  PH_CII_D16A1 (PH_CII_PARENT_POM, "ph-cii-d16a-1", EProjectType.JAVA_LIBRARY),
  PH_CII_D16B (PH_CII_PARENT_POM, "ph-cii-d16b", EProjectType.JAVA_LIBRARY),
  PH_CII_D22B (PH_CII_PARENT_POM, "ph-cii-d22b", EProjectType.JAVA_LIBRARY),
  PH_CII_D25A (PH_CII_PARENT_POM, "ph-cii-d25a", EProjectType.JAVA_LIBRARY),

  PH_UBL_PARENT_POM (null,
                     EProjectOwner.PROJECT_OWNER_PHAX,
                     "ph-ubl-parent-pom",
                     "ph-ubl",
                     EProjectType.MAVEN_POM,
                     EHasPages.FALSE,
                     EHasWiki.FALSE,
                     "10.3.0",
                     EJDK.JDK17),
  PH_UBL_BOM (PH_UBL_PARENT_POM, "ph-ubl-bom", EProjectType.MAVEN_POM),
  PH_UBL_API (PH_UBL_PARENT_POM, "ph-ubl-api", EProjectType.JAVA_LIBRARY),
  PH_UBL_TESTFILES (PH_UBL_PARENT_POM, "ph-ubl-testfiles", EProjectType.JAVA_LIBRARY),
  PH_UBL20 (PH_UBL_PARENT_POM, "ph-ubl20", EProjectType.JAVA_LIBRARY),
  PH_UBL20_CODELISTS (PH_UBL_PARENT_POM, "ph-ubl20-codelists", EProjectType.JAVA_LIBRARY),
  PH_UBL21 (PH_UBL_PARENT_POM, "ph-ubl21", EProjectType.JAVA_LIBRARY),
  PH_UBL21_CODELISTS (PH_UBL_PARENT_POM, "ph-ubl21-codelists", EProjectType.JAVA_LIBRARY),
  PH_UBL22 (PH_UBL_PARENT_POM, "ph-ubl22", EProjectType.JAVA_LIBRARY),
  PH_UBL22_CODELISTS (PH_UBL_PARENT_POM, "ph-ubl22-codelists", EProjectType.JAVA_LIBRARY),
  PH_UBL23 (PH_UBL_PARENT_POM, "ph-ubl23", EProjectType.JAVA_LIBRARY),
  PH_UBL23_CODELISTS (PH_UBL_PARENT_POM, "ph-ubl23-codelists", EProjectType.JAVA_LIBRARY),
  PH_UBL24 (PH_UBL_PARENT_POM, "ph-ubl24", EProjectType.JAVA_LIBRARY),
  PH_UBL24_CODELISTS (PH_UBL_PARENT_POM, "ph-ubl24-codelists", EProjectType.JAVA_LIBRARY),
  PH_UBL25 (PH_UBL_PARENT_POM, "ph-ubl25", EProjectType.JAVA_LIBRARY),
  PH_UBL25_CODELISTS (PH_UBL_PARENT_POM, "ph-ubl25-codelists", EProjectType.JAVA_LIBRARY),
  PH_UBLPE (PH_UBL_PARENT_POM, "ph-ublpe", EProjectType.JAVA_LIBRARY),
  PH_UBLTR (PH_UBL_PARENT_POM, "ph-ubltr", EProjectType.JAVA_LIBRARY),
  PH_UBL_DIAN (PH_UBL_PARENT_POM, "ph-ubl-dian", EProjectType.JAVA_LIBRARY),
  PH_UBL_EFORMS (PH_UBL_PARENT_POM, "ph-ubl-eforms", EProjectType.JAVA_LIBRARY),
  PH_UBL_HR (PH_UBL_PARENT_POM, "ph-ubl-hr", EProjectType.JAVA_LIBRARY),

  @HasNoBOM
  PH_MATH_PARENT_POM (null,
                      EProjectOwner.PROJECT_OWNER_PHAX,
                      "ph-math-parent-pom",
                      "ph-math",
                      EProjectType.MAVEN_POM,
                      EHasPages.FALSE,
                      EHasWiki.FALSE,
                      "6.1.0",
                      EJDK.JDK17),
  PH_MATH (PH_MATH_PARENT_POM, "ph-math", EProjectType.JAVA_LIBRARY),

  PH_JAVACC_MAVEN_PLUGIN (null,
                          EProjectOwner.PROJECT_OWNER_PHAX,
                          "ph-javacc-maven-plugin",
                          "ph-javacc-maven-plugin",
                          EProjectType.MAVEN_PLUGIN,
                          EHasPages.FALSE,
                          EHasWiki.FALSE,
                          "5.0.3",
                          EJDK.JDK17),
  PH_BUILDINFO_MAVEN_PLUGIN (null,
                             EProjectOwner.PROJECT_OWNER_PHAX,
                             "ph-buildinfo-maven-plugin",
                             "ph-buildinfo-maven-plugin",
                             EProjectType.MAVEN_PLUGIN,
                             EHasPages.FALSE,
                             EHasWiki.FALSE,
                             "5.0.3",
                             EJDK.JDK17),
  PH_DIRINDEX_MAVEN_PLUGIN (null,
                            EProjectOwner.PROJECT_OWNER_PHAX,
                            "ph-dirindex-maven-plugin",
                            "ph-dirindex-maven-plugin",
                            EProjectType.MAVEN_PLUGIN,
                            EHasPages.FALSE,
                            EHasWiki.FALSE,
                            "5.0.1",
                            EJDK.JDK17),
  PH_JSCOMPRESS_MAVEN_PLUGIN (null,
                              EProjectOwner.PROJECT_OWNER_PHAX,
                              "ph-jscompress-maven-plugin",
                              "ph-jscompress-maven-plugin",
                              EProjectType.MAVEN_PLUGIN,
                              EHasPages.FALSE,
                              EHasWiki.FALSE,
                              "3.1.1",
                              EJDK.JDK17),
  PH_MERGE_JAXB_EPISODES_MAVEN_PLUGIN (null,
                                       EProjectOwner.PROJECT_OWNER_PHAX,
                                       "ph-merge-jaxb-episodes-maven-plugin",
                                       "ph-merge-jaxb-episodes-maven-plugin",
                                       EProjectType.MAVEN_PLUGIN,
                                       EHasPages.FALSE,
                                       EHasWiki.FALSE,
                                       "0.0.7",
                                       EJDK.JDK17),

  @HasNoBOM
  PH_DATETIME_PARENT_POM (null,
                          EProjectOwner.PROJECT_OWNER_PHAX,
                          "ph-datetime-parent-pom",
                          "ph-datetime",
                          EProjectType.MAVEN_POM,
                          EHasPages.FALSE,
                          EHasWiki.FALSE,
                          "8.1.0",
                          EJDK.JDK17),
  PH_HOLIDAY (PH_DATETIME_PARENT_POM, "ph-holiday", EProjectType.JAVA_LIBRARY),

  PH_DB_PARENT_POM (null,
                    EProjectOwner.PROJECT_OWNER_PHAX,
                    "ph-db-parent-pom",
                    "ph-db",
                    EProjectType.MAVEN_POM,
                    EHasPages.FALSE,
                    EHasWiki.FALSE,
                    "8.5.5",
                    EJDK.JDK17),
  PH_DB_BOM (PH_DB_PARENT_POM, "ph-db-bom", EProjectType.MAVEN_POM),
  PH_DB_API (PH_DB_PARENT_POM, "ph-db-api", EProjectType.JAVA_LIBRARY),
  PH_DB_JDBC (PH_DB_PARENT_POM, "ph-db-jdbc", EProjectType.JAVA_LIBRARY),
  PH_DB_JPA (PH_DB_PARENT_POM, "ph-db-jpa", EProjectType.JAVA_LIBRARY),
  PH_DB_FLYWAY (PH_DB_PARENT_POM, "ph-db-flyway", EProjectType.JAVA_LIBRARY),

  PH_SCHEDULE_PARENT_POM (null,
                          EProjectOwner.PROJECT_OWNER_PHAX,
                          "ph-schedule-parent-pom",
                          "ph-schedule",
                          EProjectType.MAVEN_POM,
                          EHasPages.FALSE,
                          EHasWiki.FALSE,
                          "6.2.2",
                          EJDK.JDK17),
  PH_SCHEDULE_BOM (PH_SCHEDULE_PARENT_POM, "ph-schedule-bom", EProjectType.MAVEN_POM),
  PH_MINI_QUARTZ (PH_SCHEDULE_PARENT_POM, "ph-mini-quartz", EProjectType.JAVA_LIBRARY),
  PH_SCHEDULE (PH_SCHEDULE_PARENT_POM, "ph-schedule", EProjectType.JAVA_LIBRARY),

  PH_MASTERDATA_PARENT_POM (null,
                            EProjectOwner.PROJECT_OWNER_PHAX,
                            "ph-masterdata-parent-pom",
                            "ph-masterdata",
                            EProjectType.MAVEN_POM,
                            EHasPages.FALSE,
                            EHasWiki.FALSE,
                            "8.3.0",
                            EJDK.JDK17),
  PH_MASTERDATA_BOM (PH_MASTERDATA_PARENT_POM, "ph-masterdata-bom", EProjectType.MAVEN_POM),
  PH_MASTERDATA (PH_MASTERDATA_PARENT_POM, "ph-masterdata", EProjectType.JAVA_LIBRARY),
  PH_TENANCY (PH_MASTERDATA_PARENT_POM, "ph-tenancy", EProjectType.JAVA_LIBRARY),
  PH_TENANCY_ACCAREA (PH_MASTERDATA_PARENT_POM, "ph-tenancy-accarea", EProjectType.JAVA_LIBRARY),

  PH_WEB_PARENT_POM (null,
                     EProjectOwner.PROJECT_OWNER_PHAX,
                     "ph-web-parent-pom",
                     "ph-web",
                     EProjectType.MAVEN_POM,
                     EHasPages.FALSE,
                     EHasWiki.FALSE,
                     "11.5.2",
                     EJDK.JDK17),
  PH_WEB_BOM (PH_WEB_PARENT_POM, "ph-web-bom", EProjectType.MAVEN_POM),
  PH_DNS (PH_WEB_PARENT_POM, "ph-dns", EProjectType.JAVA_LIBRARY),
  PH_NETWORK (PH_WEB_PARENT_POM, "ph-network", EProjectType.JAVA_LIBRARY),
  PH_SERVLET (PH_WEB_PARENT_POM, "ph-servlet", EProjectType.JAVA_LIBRARY),
  PH_USERAGENT (PH_WEB_PARENT_POM, "ph-useragent", EProjectType.JAVA_LIBRARY),
  PH_MAIL (PH_WEB_PARENT_POM, "ph-mail", EProjectType.JAVA_LIBRARY),
  PH_SMTP (PH_WEB_PARENT_POM, "ph-smtp", EProjectType.JAVA_LIBRARY),
  PH_HTTPCLIENT (PH_WEB_PARENT_POM, "ph-httpclient", EProjectType.JAVA_LIBRARY),
  PH_SITEMAP (PH_WEB_PARENT_POM, "ph-sitemap", EProjectType.JAVA_LIBRARY),
  PH_WEB (PH_WEB_PARENT_POM, "ph-web", EProjectType.JAVA_LIBRARY),
  PH_XSERVLET (PH_WEB_PARENT_POM, "ph-xservlet", EProjectType.JAVA_LIBRARY),
  PH_JSCH (PH_WEB_PARENT_POM, "ph-jsch", EProjectType.JAVA_LIBRARY),

  @HasNoBOM
  PH_CSS_PARENT_POM (null,
                     EProjectOwner.PROJECT_OWNER_PHAX,
                     "ph-css-parent-pom",
                     "ph-css",
                     EProjectType.MAVEN_POM,
                     EHasPages.FALSE,
                     EHasWiki.FALSE,
                     "8.4.1",
                     EJDK.JDK17),
  PH_CSS (PH_CSS_PARENT_POM, "ph-css", EProjectType.JAVA_LIBRARY),
  PH_CSSCOMPRESS_MAVEN_PLUGIN (PH_CSS_PARENT_POM, "ph-csscompress-maven-plugin", EProjectType.MAVEN_PLUGIN),

  PH_OTON_PARENT_POM (null,
                      EProjectOwner.PROJECT_OWNER_PHAX,
                      "ph-oton-parent-pom",
                      "ph-oton",
                      EProjectType.MAVEN_POM,
                      EHasPages.FALSE,
                      EHasWiki.FALSE,
                      "10.11.0",
                      EJDK.JDK17),
  PH_OTON_BOM (PH_OTON_PARENT_POM, "ph-oton-bom", EProjectType.MAVEN_POM),
  PH_OTON_HTML (PH_OTON_PARENT_POM, "ph-oton-html", EProjectType.JAVA_LIBRARY),
  PH_OTON_MARKDOWN (PH_OTON_PARENT_POM, "ph-oton-markdown", EProjectType.JAVA_LIBRARY),
  PH_OTON_JSCODE (PH_OTON_PARENT_POM, "ph-oton-jscode", EProjectType.JAVA_LIBRARY),
  PH_OTON_JQUERY (PH_OTON_PARENT_POM, "ph-oton-jquery", EProjectType.JAVA_LIBRARY),
  PH_OTON_ATOM (PH_OTON_PARENT_POM, "ph-oton-atom", EProjectType.JAVA_LIBRARY),
  PH_OTON_IO (PH_OTON_PARENT_POM, "ph-oton-io", EProjectType.JAVA_LIBRARY),
  PH_OTON_APP (PH_OTON_PARENT_POM, "ph-oton-app", EProjectType.JAVA_LIBRARY),
  PH_OTON_AUDIT (PH_OTON_PARENT_POM, "ph-oton-audit", EProjectType.JAVA_LIBRARY),
  PH_OTON_AJAX (PH_OTON_PARENT_POM, "ph-oton-ajax", EProjectType.JAVA_LIBRARY),
  PH_OTON_API (PH_OTON_PARENT_POM, "ph-oton-api", EProjectType.JAVA_LIBRARY),
  PH_OTON_CONNECT (PH_OTON_PARENT_POM, "ph-oton-connect", EProjectType.JAVA_LIBRARY),
  PH_OTON_MGRS (PH_OTON_PARENT_POM, "ph-oton-mgrs", EProjectType.JAVA_LIBRARY),
  PH_OTON_CORE (PH_OTON_PARENT_POM, "ph-oton-core", EProjectType.JAVA_LIBRARY),
  PH_OTON_EXCHANGE (PH_OTON_PARENT_POM, "ph-oton-exchange", EProjectType.JAVA_LIBRARY),
  PH_OTON_JDBC (PH_OTON_PARENT_POM, "ph-oton-jdbc", EProjectType.JAVA_LIBRARY),
  PH_OTON_JETTY (PH_OTON_PARENT_POM, "ph-oton-jetty", EProjectType.JAVA_LIBRARY),
  PH_OTON_SECURITY (PH_OTON_PARENT_POM, "ph-oton-security", EProjectType.JAVA_LIBRARY),
  PH_OTON_TINYMCE4 (PH_OTON_PARENT_POM, "ph-oton-tinymce4", EProjectType.JAVA_LIBRARY),
  PH_OTON_DATATABLES (PH_OTON_PARENT_POM, "ph-oton-datatables", EProjectType.JAVA_LIBRARY),
  PH_OTON_UICORE (PH_OTON_PARENT_POM, "ph-oton-uicore", EProjectType.JAVA_LIBRARY),
  PH_OTON_ICON (PH_OTON_PARENT_POM, "ph-oton-icon", EProjectType.JAVA_LIBRARY),
  PH_OTON_UICTRLS (PH_OTON_PARENT_POM, "ph-oton-uictrls", EProjectType.JAVA_LIBRARY),

  PH_OTON_ICON_PARENT_POM (null,
                           EProjectOwner.PROJECT_OWNER_PHAX,
                           "ph-oton-icon-parent-pom",
                           "ph-oton-icon",
                           EProjectType.MAVEN_POM,
                           EHasPages.FALSE,
                           EHasWiki.FALSE,
                           "1.0.2",
                           EJDK.JDK17),
  PH_OTON_ICON_BOM (PH_OTON_ICON_PARENT_POM, "ph-oton-icon-bom", EProjectType.MAVEN_POM),
  PH_OTON_ICON_FONTAWESOME4 (PH_OTON_ICON_PARENT_POM, "ph-oton-icon-fontawesome4", EProjectType.JAVA_LIBRARY),
  PH_OTON_ICON_FONTAWESOME5 (PH_OTON_ICON_PARENT_POM, "ph-oton-icon-fontawesome5", EProjectType.JAVA_LIBRARY),
  PH_OTON_ICON_FONTAWESOME6 (PH_OTON_ICON_PARENT_POM, "ph-oton-icon-fontawesome6", EProjectType.JAVA_LIBRARY),
  PH_OTON_ICON_MATERIALDESIGN (PH_OTON_ICON_PARENT_POM, "ph-oton-icon-materialdesign", EProjectType.JAVA_LIBRARY),
  PH_OTON_ICON_BOOTSTRAP (PH_OTON_ICON_PARENT_POM, "ph-oton-icon-bootstrap", EProjectType.JAVA_LIBRARY),

  PH_OTON_BOOTSTRAP3_PARENT_POM (null,
                                 EProjectOwner.PROJECT_OWNER_PHAX,
                                 "ph-oton-bootstrap3-parent-pom",
                                 "ph-oton-bootstrap3",
                                 EProjectType.MAVEN_POM,
                                 EHasPages.FALSE,
                                 EHasWiki.FALSE,
                                 "10.2.3",
                                 EJDK.JDK17),
  PH_OTON_BOOTSTRAP3_BOM (PH_OTON_BOOTSTRAP3_PARENT_POM, "ph-oton-bootstrap3-bom", EProjectType.MAVEN_POM),
  PH_OTON_BOOTSTRAP3 (PH_OTON_BOOTSTRAP3_PARENT_POM, "ph-oton-bootstrap3", EProjectType.JAVA_LIBRARY),
  PH_OTON_BOOTSTRAP3_DEMO (PH_OTON_BOOTSTRAP3_PARENT_POM, "ph-oton-bootstrap3-demo", EProjectType.JAVA_WEB_APPLICATION),
  PH_OTON_BOOTSTRAP3_PAGES (PH_OTON_BOOTSTRAP3_PARENT_POM, "ph-oton-bootstrap3-pages", EProjectType.JAVA_LIBRARY),
  PH_OTON_BOOTSTRAP3_STUB (PH_OTON_BOOTSTRAP3_PARENT_POM, "ph-oton-bootstrap3-stub", EProjectType.JAVA_LIBRARY),
  PH_OTON_BOOTSTRAP3_UICTRLS (PH_OTON_BOOTSTRAP3_PARENT_POM, "ph-oton-bootstrap3-uictrls", EProjectType.JAVA_LIBRARY),

  PH_OTON_BOOTSTRAP4_PARENT_POM (null,
                                 EProjectOwner.PROJECT_OWNER_PHAX,
                                 "ph-oton-bootstrap4-parent-pom",
                                 "ph-oton-bootstrap4",
                                 EProjectType.MAVEN_POM,
                                 EHasPages.FALSE,
                                 EHasWiki.FALSE,
                                 "10.2.5",
                                 EJDK.JDK17),
  PH_OTON_BOOTSTRAP4_BOM (PH_OTON_BOOTSTRAP4_PARENT_POM, "ph-oton-bootstrap4-bom", EProjectType.MAVEN_POM),
  PH_OTON_BOOTSTRAP4 (PH_OTON_BOOTSTRAP4_PARENT_POM, "ph-oton-bootstrap4", EProjectType.JAVA_LIBRARY),
  PH_OTON_BOOTSTRAP4_DEMO (PH_OTON_BOOTSTRAP4_PARENT_POM, "ph-oton-bootstrap4-demo", EProjectType.JAVA_WEB_APPLICATION),
  PH_OTON_BOOTSTRAP4_PAGES (PH_OTON_BOOTSTRAP4_PARENT_POM, "ph-oton-bootstrap4-pages", EProjectType.JAVA_LIBRARY),
  PH_OTON_BOOTSTRAP4_STUB (PH_OTON_BOOTSTRAP4_PARENT_POM, "ph-oton-bootstrap4-stub", EProjectType.JAVA_LIBRARY),
  PH_OTON_BOOTSTRAP4_UICTRLS (PH_OTON_BOOTSTRAP4_PARENT_POM, "ph-oton-bootstrap4-uictrls", EProjectType.JAVA_LIBRARY),

  PH_OTON_BOOTSTRAP5_PARENT_POM (null,
                                 EProjectOwner.PROJECT_OWNER_PHAX,
                                 "ph-oton-bootstrap5-parent-pom",
                                 "ph-oton-bootstrap5",
                                 EProjectType.MAVEN_POM,
                                 EHasPages.FALSE,
                                 EHasWiki.FALSE,
                                 "1.1.0",
                                 EJDK.JDK17),
  PH_OTON_BOOTSTRAP5_BOM (PH_OTON_BOOTSTRAP5_PARENT_POM, "ph-oton-bootstrap5-bom", EProjectType.MAVEN_POM),
  PH_OTON_BOOTSTRAP5 (PH_OTON_BOOTSTRAP5_PARENT_POM, "ph-oton-bootstrap5", EProjectType.JAVA_LIBRARY),
  PH_OTON_BOOTSTRAP5_DEMO (PH_OTON_BOOTSTRAP5_PARENT_POM, "ph-oton-bootstrap5-demo", EProjectType.JAVA_WEB_APPLICATION),
  PH_OTON_BOOTSTRAP5_PAGES (PH_OTON_BOOTSTRAP5_PARENT_POM, "ph-oton-bootstrap5-pages", EProjectType.JAVA_LIBRARY),
  PH_OTON_BOOTSTRAP5_STUB (PH_OTON_BOOTSTRAP5_PARENT_POM, "ph-oton-bootstrap5-stub", EProjectType.JAVA_LIBRARY),
  PH_OTON_BOOTSTRAP5_UICTRLS (PH_OTON_BOOTSTRAP5_PARENT_POM, "ph-oton-bootstrap5-uictrls", EProjectType.JAVA_LIBRARY),

  PHOXTROT_PARENT_POM (null,
                       EProjectOwner.PROJECT_OWNER_PHAX,
                       "phoxtrot-parent-pom",
                       "phoxtrot",
                       EProjectType.MAVEN_POM,
                       EHasPages.FALSE,
                       EHasWiki.FALSE,
                       "0.6.1",
                       EJDK.JDK21),
  PHOXTROT_BOM (PHOXTROT_PARENT_POM, "phoxtrot-bom", EProjectType.MAVEN_POM),
  PHOXTROT_CLI (PHOXTROT_PARENT_POM, "phoxtrot-cli", EProjectType.JAVA_APPLICATION),
  PHOXTROT_XDM (PHOXTROT_PARENT_POM, "phoxtrot-xdm", EProjectType.JAVA_LIBRARY),
  PHOXTROT_XPATH (PHOXTROT_PARENT_POM, "phoxtrot-xpath", EProjectType.JAVA_LIBRARY),
  PHOXTROT_XSLT (PHOXTROT_PARENT_POM, "phoxtrot-xslt", EProjectType.JAVA_LIBRARY),
  PHOXTROT_XSD (PHOXTROT_PARENT_POM, "phoxtrot-xsd", EProjectType.JAVA_LIBRARY),
  @IsExcludedFromBOM
  PHOXTROT_XPATH_CONFORMANCE (PHOXTROT_PARENT_POM, "phoxtrot-xpath-conformance", EProjectType.JAVA_LIBRARY),
  @IsExcludedFromBOM
  PHOXTROT_XSLT_CONFORMANCE (PHOXTROT_PARENT_POM, "phoxtrot-xslt-conformance", EProjectType.JAVA_LIBRARY),
  @IsExcludedFromBOM
  PHOXTROT_XSD_CONFORMANCE (PHOXTROT_PARENT_POM, "phoxtrot-xsd-conformance", EProjectType.JAVA_LIBRARY),

  PH_SCHEMATRON_PARENT_POM (null,
                            EProjectOwner.PROJECT_OWNER_PHAX,
                            "ph-schematron-parent-pom",
                            "ph-schematron",
                            EProjectType.MAVEN_POM,
                            EHasPages.TRUE,
                            EHasWiki.TRUE,
                            "11.2.2",
                            EJDK.JDK21, // Branch "v10"
                            ProjectTail.builder ().lastPublishedVersion ("10.3.6").minJDK (EJDK.JDK17).build ()),
  PH_SCHEMATRON_BOM (PH_SCHEMATRON_PARENT_POM, "ph-schematron-bom", EProjectType.MAVEN_POM),
  PH_SCHEMATRON_API (PH_SCHEMATRON_PARENT_POM, "ph-schematron-api", EProjectType.JAVA_LIBRARY),
  PH_SCHEMATRON_SAXON (PH_SCHEMATRON_PARENT_POM, "ph-schematron-saxon", EProjectType.JAVA_LIBRARY),
  PH_SCHEMATRON_PHOXTROT (PH_SCHEMATRON_PARENT_POM, "ph-schematron-phoxtrot", EProjectType.JAVA_LIBRARY),
  PH_SCHEMATRON_MODEL (PH_SCHEMATRON_PARENT_POM, "ph-schematron-model", EProjectType.JAVA_LIBRARY),
  PH_SCHEMATRON_STREAMABILITY (PH_SCHEMATRON_PARENT_POM, "ph-schematron-streamability", EProjectType.JAVA_LIBRARY),
  PH_SCHEMATRON_XSLT (PH_SCHEMATRON_PARENT_POM, "ph-schematron-xslt", EProjectType.JAVA_LIBRARY),
  PH_SCHEMATRON_ISOSCH (PH_SCHEMATRON_PARENT_POM, "ph-schematron-isosch", EProjectType.JAVA_LIBRARY),
  PH_SCHEMATRON_SCHXSLT (PH_SCHEMATRON_PARENT_POM, "ph-schematron-schxslt", EProjectType.JAVA_LIBRARY),
  PH_SCHEMATRON_SCHXSLT2 (PH_SCHEMATRON_PARENT_POM, "ph-schematron-schxslt2", EProjectType.JAVA_LIBRARY),
  PH_SCHEMATRON_PURE_XPATH (PH_SCHEMATRON_PARENT_POM,
                            "ph-schematron-pure",
                            "ph-schematron-pure-xpath",
                            EProjectType.JAVA_LIBRARY),
  PH_SCHEMATRON_PURE_XSLT (PH_SCHEMATRON_PARENT_POM, "ph-schematron-pure-xslt", EProjectType.JAVA_LIBRARY),
  PH_SCHEMATRON_ENGINE_FACTORY (PH_SCHEMATRON_PARENT_POM, "ph-schematron-engine-factory", EProjectType.JAVA_LIBRARY),
  PH_SCHEMATRON_TESTFILES (PH_SCHEMATRON_PARENT_POM, "ph-schematron-testfiles", EProjectType.JAVA_LIBRARY),
  PH_SCHEMATRON_VALIDATOR (PH_SCHEMATRON_PARENT_POM, "ph-schematron-validator", EProjectType.JAVA_LIBRARY),
  PH_SCHEMATRON_CLI (PH_SCHEMATRON_PARENT_POM, "ph-schematron-cli", EProjectType.JAVA_APPLICATION),
  PH_SCHEMATRON_MAVEN_PLUGIN (PH_SCHEMATRON_PARENT_POM, "ph-schematron-maven-plugin", EProjectType.MAVEN_PLUGIN),
  PH_SCHEMATRON_ANT_TASK (PH_SCHEMATRON_PARENT_POM, "ph-schematron-ant-task", EProjectType.JAVA_LIBRARY),
  @IsExcludedFromBOM
  PH_SCHEMATRON_BENCHMARKS (PH_SCHEMATRON_PARENT_POM, "ph-schematron-benchmarks", EProjectType.JAVA_LIBRARY),
  @IsExcludedFromBOM
  PH_SCHEMATRON_IT (PH_SCHEMATRON_PARENT_POM, "ph-schematron-it", EProjectType.JAVA_LIBRARY),

  SCHOTSPOT_PARENT_POM (null,
                        EProjectOwner.PROJECT_OWNER_PHAX,
                        "schotspot-parent-pom",
                        "schotspot",
                        EProjectType.MAVEN_POM,
                        EHasPages.FALSE,
                        EHasWiki.FALSE,
                        "0.1.1",
                        EJDK.JDK21),
  SCHOTSPOT_BOM (SCHOTSPOT_PARENT_POM, "schotspot-bom", EProjectType.MAVEN_POM),
  SCHOTSPOT_RESULT (SCHOTSPOT_PARENT_POM, "schotspot-result", EProjectType.JAVA_LIBRARY),
  SCHOTSPOT_CORE (SCHOTSPOT_PARENT_POM, "schotspot-core", EProjectType.JAVA_LIBRARY),
  @IsIncludedInBOM
  SCHOTSPOT_CLI (SCHOTSPOT_PARENT_POM, "schotspot-cli", EProjectType.JAVA_APPLICATION),

  PHASE2_PARENT_POM (null,
                     EProjectOwner.PROJECT_OWNER_PHAX,
                     "phase2-parent-pom",
                     "phase2",
                     EProjectType.MAVEN_POM,
                     EHasPages.FALSE,
                     EHasWiki.TRUE,
                     "6.3.2",
                     EJDK.JDK17, // Branch "v5.1"
                     ProjectTail.builder ().lastPublishedVersion ("5.1.10").minJDK (EJDK.JDK11).build (), // Branch
                                                                                                          // "5.0.x"
                     ProjectTail.builder ()
                                .lastPublishedVersion ("5.0.8")
                                .minJDK (EJDK.JDK11)
                                .maintained (false)
                                .build ()),
  PHASE2_BOM (PHASE2_PARENT_POM, "phase2-bom", EProjectType.MAVEN_POM),
  PHASE2_LIB (PHASE2_PARENT_POM, "phase2-lib", EProjectType.JAVA_LIBRARY),
  PHASE2_PARTNERSHIP_MONGODB (PHASE2_PARENT_POM, "phase2-partnership-mongodb", EProjectType.JAVA_LIBRARY),
  PHASE2_SERVLET (PHASE2_PARENT_POM, "phase2-servlet", EProjectType.JAVA_LIBRARY),
  @IsExcludedFromBOM
  PHASE2_SERVER (PHASE2_PARENT_POM, "phase2-server", EProjectType.JAVA_LIBRARY),
  PHASE2_DEMO_WEBAPP (PHASE2_PARENT_POM, "phase2-demo-webapp", EProjectType.JAVA_WEB_APPLICATION),
  PHASE2_DEMO_SPRING_BOOT (PHASE2_PARENT_POM, "phase2-demo-spring-boot", EProjectType.JAVA_APPLICATION),

  PH_DIVER_PARENT_POM (null,
                       EProjectOwner.PROJECT_OWNER_PHAX,
                       "ph-diver-parent-pom",
                       "ph-diver",
                       EProjectType.MAVEN_POM,
                       EHasPages.FALSE,
                       EHasWiki.FALSE,
                       "4.6.0",
                       EJDK.JDK17),
  PH_DIVER_BOM (PH_DIVER_PARENT_POM, "ph-diver-bom", EProjectType.MAVEN_POM),
  PH_DIVER_API (PH_DIVER_PARENT_POM, "ph-diver-api", EProjectType.JAVA_LIBRARY),
  PH_DIVER_REPO (PH_DIVER_PARENT_POM, "ph-diver-repo", EProjectType.JAVA_LIBRARY),
  PH_DIVER_REPO_CONFIG (PH_DIVER_PARENT_POM, "ph-diver-repo-config", EProjectType.JAVA_LIBRARY),
  PH_DIVER_REPO_HTTP (PH_DIVER_PARENT_POM, "ph-diver-repo-http", EProjectType.JAVA_LIBRARY),
  PH_DIVER_REPO_S3 (PH_DIVER_PARENT_POM, "ph-diver-repo-s3", EProjectType.JAVA_LIBRARY),

  PHIVE_PARENT_POM (null,
                    EProjectOwner.PROJECT_OWNER_PHAX,
                    "phive-parent-pom",
                    "phive",
                    EProjectType.MAVEN_POM,
                    EHasPages.FALSE,
                    EHasWiki.FALSE,
                    "13.0.3",
                    EJDK.JDK21,
                    ProjectTail.builder ().lastPublishedVersion ("12.5.0").minJDK (EJDK.JDK17).build ()),
  PHIVE_BOM (PHIVE_PARENT_POM, "phive-bom", EProjectType.MAVEN_POM),
  PHIVE_API (PHIVE_PARENT_POM, "phive-api", EProjectType.JAVA_LIBRARY),
  PHIVE_VES_MODEL (PHIVE_PARENT_POM, "phive-ves-model", EProjectType.JAVA_LIBRARY),
  PHIVE_VES_REPO (PHIVE_PARENT_POM, "phive-ves-repo", EProjectType.JAVA_LIBRARY),
  PHIVE_XML_SOURCE (PHIVE_PARENT_POM, "phive-xml-source", EProjectType.JAVA_LIBRARY),
  PHIVE_XML (PHIVE_PARENT_POM, "phive-xml", EProjectType.JAVA_LIBRARY),
  PHIVE_VES_ENGINE (PHIVE_PARENT_POM, "phive-ves-engine", EProjectType.JAVA_LIBRARY),
  PHIVE_RESULT (PHIVE_PARENT_POM, "phive-result", EProjectType.JAVA_LIBRARY),
  PHIVE_RESULT_HTML (PHIVE_PARENT_POM, "phive-result-html", EProjectType.JAVA_LIBRARY),
  PHIVE_RESULT_PDF (PHIVE_PARENT_POM, "phive-result-pdf", EProjectType.JAVA_LIBRARY),
  PHIVE_BINARY (PHIVE_PARENT_POM, "phive-binary", EProjectType.JAVA_LIBRARY),

  PH_SCUBA_PARENT_POM (null,
                       EProjectOwner.PROJECT_OWNER_PHAX,
                       "ph-scuba-parent-pom",
                       "ph-scuba",
                       EProjectType.MAVEN_POM,
                       EHasPages.FALSE,
                       EHasWiki.TRUE,
                       "2.0.0",
                       EJDK.JDK21),
  PH_SCUBA_BOM (PH_SCUBA_PARENT_POM, "ph-scuba-bom", EProjectType.MAVEN_POM),
  PH_SCUBA_API (PH_SCUBA_PARENT_POM, "ph-scuba-api", EProjectType.JAVA_LIBRARY),
  PH_SCUBA_CLI (PH_SCUBA_PARENT_POM, "ph-scuba-cli", EProjectType.JAVA_APPLICATION),
  PH_SCUBA_CORE (PH_SCUBA_PARENT_POM, "ph-scuba-core", EProjectType.JAVA_LIBRARY),
  PH_SCUBA_PHIVE (PH_SCUBA_PARENT_POM, "ph-scuba-phive", EProjectType.JAVA_LIBRARY),

  PEPPOL_COMMONS_PARENT_POM (null,
                             EProjectOwner.PROJECT_OWNER_PHAX,
                             "peppol-commons-parent-pom",
                             "peppol-commons",
                             EProjectType.MAVEN_POM,
                             EHasPages.FALSE,
                             EHasWiki.FALSE,
                             "13.4.1",
                             EJDK.JDK17),
  PEPPOL_COMMONS_BOM (PEPPOL_COMMONS_PARENT_POM, "peppol-commons-bom", EProjectType.MAVEN_POM),
  EDELIVERY_COMMONS (PEPPOL_COMMONS_PARENT_POM, "edelivery-commons", EProjectType.JAVA_LIBRARY),
  PEPPOL_ID_DATATYPES (PEPPOL_COMMONS_PARENT_POM, "peppol-id-datatypes", EProjectType.JAVA_LIBRARY),
  PEPPOL_CODELIST_DATATYPES (PEPPOL_COMMONS_PARENT_POM, "peppol-codelist-datatypes", EProjectType.JAVA_LIBRARY),
  EDELIVERY_ID (PEPPOL_COMMONS_PARENT_POM, "edelivery-id", EProjectType.JAVA_LIBRARY),
  PEPPOL_ID (PEPPOL_COMMONS_PARENT_POM, "peppol-id", EProjectType.JAVA_LIBRARY),
  BDXR_ID (PEPPOL_COMMONS_PARENT_POM, "bdxr-id", EProjectType.JAVA_LIBRARY),
  PEPPOL_ID_CHECKS (PEPPOL_COMMONS_PARENT_POM, "peppol-id-checks", EProjectType.JAVA_LIBRARY),
  PEPPOL_COMMONS (PEPPOL_COMMONS_PARENT_POM, "peppol-commons", EProjectType.JAVA_LIBRARY),
  PEPPOL_TESTFILES (PEPPOL_COMMONS_PARENT_POM, "peppol-testfiles", EProjectType.JAVA_LIBRARY),
  EDELIVERY_SBDH (PEPPOL_COMMONS_PARENT_POM, "edelivery-sbdh", EProjectType.JAVA_LIBRARY),
  PEPPOL_SBDH (PEPPOL_COMMONS_PARENT_POM, "peppol-sbdh", EProjectType.JAVA_LIBRARY),
  PEPPOL_SML_CLIENT (PEPPOL_COMMONS_PARENT_POM, "peppol-sml-client", EProjectType.JAVA_LIBRARY),
  PEPPOL_SMP_DATATYPES (PEPPOL_COMMONS_PARENT_POM, "peppol-smp-datatypes", EProjectType.JAVA_LIBRARY),
  SMP_CLIENT_BASE (PEPPOL_COMMONS_PARENT_POM, "smp-client-base", EProjectType.JAVA_LIBRARY),
  PEPPOL_SMP_CLIENT (PEPPOL_COMMONS_PARENT_POM, "peppol-smp-client", EProjectType.JAVA_LIBRARY),
  PEPPOL_DIRECTORY_BUSINESSCARD (PEPPOL_COMMONS_PARENT_POM, "peppol-directory-businesscard", EProjectType.JAVA_LIBRARY),
  PEPPOL_MLR (PEPPOL_COMMONS_PARENT_POM, "peppol-mlr", EProjectType.JAVA_LIBRARY),
  PEPPOL_MLS (PEPPOL_COMMONS_PARENT_POM, "peppol-mls", EProjectType.JAVA_LIBRARY),
  DBNALLIANCE_COMMONS (PEPPOL_COMMONS_PARENT_POM, "dbnalliance-commons", EProjectType.JAVA_LIBRARY),
  DBNALLIANCE_XHE (PEPPOL_COMMONS_PARENT_POM, "dbnalliance-xhe", EProjectType.JAVA_LIBRARY),
  HREDELIVERY_COMMONS (PEPPOL_COMMONS_PARENT_POM, "hredelivery-commons", EProjectType.JAVA_LIBRARY),

  PEPPOL_REPORTING_PARENT_POM (null,
                               EProjectOwner.PROJECT_OWNER_PHAX,
                               "peppol-reporting-parent-pom",
                               "peppol-reporting",
                               EProjectType.MAVEN_POM,
                               EHasPages.FALSE,
                               EHasWiki.FALSE,
                               "5.0.1",
                               EJDK.JDK17),
  PEPPOL_REPORTING_BOM (PEPPOL_REPORTING_PARENT_POM, "peppol-reporting-bom", EProjectType.MAVEN_POM),
  PEPPOL_REPORTING_TESTFILES (PEPPOL_REPORTING_PARENT_POM, "peppol-reporting-testfiles", EProjectType.JAVA_LIBRARY),
  PEPPOL_REPORTING_TEST (PEPPOL_REPORTING_PARENT_POM, "peppol-reporting-test", EProjectType.JAVA_LIBRARY),
  PEPPOL_REPORTING_DATATYPES (PEPPOL_REPORTING_PARENT_POM, "peppol-reporting-datatypes", EProjectType.JAVA_LIBRARY),
  PEPPOL_REPORTING_API (PEPPOL_REPORTING_PARENT_POM, "peppol-reporting-api", EProjectType.JAVA_LIBRARY),
  PEPPOL_REPORTING (PEPPOL_REPORTING_PARENT_POM, "peppol-reporting", EProjectType.JAVA_LIBRARY),
  PEPPOL_REPORTING_BACKEND_CSV (PEPPOL_REPORTING_PARENT_POM, "peppol-reporting-backend-csv", EProjectType.JAVA_LIBRARY),
  PEPPOL_REPORTING_BACKEND_INMEMORY (PEPPOL_REPORTING_PARENT_POM,
                                     "peppol-reporting-backend-inmemory",
                                     EProjectType.JAVA_LIBRARY),
  PEPPOL_REPORTING_BACKEND_MONGODB (PEPPOL_REPORTING_PARENT_POM,
                                    "peppol-reporting-backend-mongodb",
                                    EProjectType.JAVA_LIBRARY),
  PEPPOL_REPORTING_BACKEND_REDIS (PEPPOL_REPORTING_PARENT_POM,
                                  "peppol-reporting-backend-redis",
                                  EProjectType.JAVA_LIBRARY),
  PEPPOL_REPORTING_BACKEND_HTTPCLIENT (PEPPOL_REPORTING_PARENT_POM,
                                       "peppol-reporting-backend-httpclient",
                                       EProjectType.JAVA_LIBRARY),
  PEPPOL_REPORTING_BACKEND_SQL (PEPPOL_REPORTING_PARENT_POM, "peppol-reporting-backend-sql", EProjectType.JAVA_LIBRARY),

  PEPPOL_AP_SUPPORT_PARENT_POM (null,
                                EProjectOwner.PROJECT_OWNER_PHAX,
                                "peppol-ap-support-parent-pom",
                                "peppol-ap-support",
                                EProjectType.MAVEN_POM,
                                EHasPages.FALSE,
                                EHasWiki.FALSE,
                                "2.5.0",
                                EJDK.JDK17),
  PEPPOL_AP_SUPPORT_BOM (PEPPOL_AP_SUPPORT_PARENT_POM, "peppol-ap-support-bom", EProjectType.MAVEN_POM),
  PEPPOL_AP_SUPPORT (PEPPOL_AP_SUPPORT_PARENT_POM, "peppol-ap-support", EProjectType.JAVA_LIBRARY),
  PEPPOL_REPORTING_SUPPORT (PEPPOL_AP_SUPPORT_PARENT_POM, "peppol-reporting-support", EProjectType.JAVA_LIBRARY),

  PEPPOL_OM_PARENT_POM (null,
                        EProjectOwner.PROJECT_OWNER_PHAX,
                        "peppol-om-parent-pom",
                        "peppol-om",
                        EProjectType.MAVEN_POM,
                        EHasPages.FALSE,
                        EHasWiki.FALSE,
                        "1.2.5",
                        EJDK.JDK17),
  PEPPOL_OM_BOM (PEPPOL_OM_PARENT_POM, "peppol-om-bom", EProjectType.MAVEN_POM),
  PEPPOL_OM_TESTFILES (PEPPOL_OM_PARENT_POM, "peppol-om-testfiles", EProjectType.JAVA_LIBRARY),
  PEPPOL_OM_TDD_DATATYPES (PEPPOL_OM_PARENT_POM, "peppol-om-tdd-datatypes", EProjectType.JAVA_LIBRARY),
  PEPPOL_OM_TDD (PEPPOL_OM_PARENT_POM, "peppol-om-tdd", EProjectType.JAVA_LIBRARY),

  PEPPOL_SK_PARENT_POM (null,
                        EProjectOwner.PROJECT_OWNER_PHAX,
                        "peppol-sk-parent-pom",
                        "peppol-sk",
                        EProjectType.MAVEN_POM,
                        EHasPages.FALSE,
                        EHasWiki.FALSE,
                        "1.1.0",
                        EJDK.JDK17),
  PEPPOL_SK_BOM (PEPPOL_SK_PARENT_POM, "peppol-sk-bom", EProjectType.MAVEN_POM),
  PEPPOL_SK_TESTFILES (PEPPOL_SK_PARENT_POM, "peppol-sk-testfiles", EProjectType.JAVA_LIBRARY),
  PEPPOL_SK_TDD_DATATYPES (PEPPOL_SK_PARENT_POM, "peppol-sk-tdd-datatypes", EProjectType.JAVA_LIBRARY),
  PEPPOL_SK_TDD (PEPPOL_SK_PARENT_POM, "peppol-sk-tdd", EProjectType.JAVA_LIBRARY),

  PEPPOL_UAE_PARENT_POM (null,
                         EProjectOwner.PROJECT_OWNER_PHAX,
                         "peppol-uae-parent-pom",
                         "peppol-uae",
                         EProjectType.MAVEN_POM,
                         EHasPages.FALSE,
                         EHasWiki.FALSE,
                         "1.2.1",
                         EJDK.JDK17),
  PEPPOL_UAE_BOM (PEPPOL_UAE_PARENT_POM, "peppol-uae-bom", EProjectType.MAVEN_POM),
  PEPPOL_UAE_TESTFILES (PEPPOL_UAE_PARENT_POM, "peppol-uae-testfiles", EProjectType.JAVA_LIBRARY),
  PEPPOL_UAE_TDD_DATATYPES (PEPPOL_UAE_PARENT_POM, "peppol-uae-tdd-datatypes", EProjectType.JAVA_LIBRARY),
  PEPPOL_UAE_TDD (PEPPOL_UAE_PARENT_POM, "peppol-uae-tdd", EProjectType.JAVA_LIBRARY),

  PEPPOL_VIDA_PARENT_POM (null,
                          EProjectOwner.PROJECT_OWNER_PHAX,
                          "peppol-vida-parent-pom",
                          "peppol-vida",
                          EProjectType.MAVEN_POM,
                          EHasPages.FALSE,
                          EHasWiki.FALSE,
                          "0.11.3",
                          EJDK.JDK17),
  PEPPOL_VIDA_BOM (PEPPOL_VIDA_PARENT_POM, "peppol-vida-bom", EProjectType.MAVEN_POM),
  PEPPOL_VIDA_TESTFILES (PEPPOL_VIDA_PARENT_POM, "peppol-vida-testfiles", EProjectType.JAVA_LIBRARY),
  PEPPOL_VIDA_TDD_DATATYPES (PEPPOL_VIDA_PARENT_POM, "peppol-vida-tdd-datatypes", EProjectType.JAVA_LIBRARY),
  PEPPOL_VIDA_TDD (PEPPOL_VIDA_PARENT_POM, "peppol-vida-tdd", EProjectType.JAVA_LIBRARY),

  PHIVE_RULES_SHARED (null,
                      EProjectOwner.PROJECT_OWNER_PHAX,
                      "phive-rules-shared",
                      "phive-rules-shared",
                      EProjectType.JAVA_LIBRARY,
                      EHasPages.FALSE,
                      EHasWiki.FALSE,
                      "2.0.0",
                      EJDK.JDK21),

  PHIVE_RULES_FOUNDATIONS_PARENT_POM (null,
                                      EProjectOwner.PROJECT_OWNER_PHAX,
                                      "phive-rules-foundations-parent-pom",
                                      "phive-rules-foundations",
                                      EProjectType.MAVEN_POM,
                                      EHasPages.FALSE,
                                      EHasWiki.FALSE,
                                      "6.0.0",
                                      EJDK.JDK21),
  PHIVE_RULES_FOUNDATIONS_BOM (PHIVE_RULES_FOUNDATIONS_PARENT_POM,
                               "phive-rules-foundations-bom",
                               EProjectType.MAVEN_POM),
  PHIVE_RULES_CII (PHIVE_RULES_FOUNDATIONS_PARENT_POM, "phive-rules-cii", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_CRS (PHIVE_RULES_FOUNDATIONS_PARENT_POM, "phive-rules-crs", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_EBINTERFACE (PHIVE_RULES_FOUNDATIONS_PARENT_POM, "phive-rules-ebinterface", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_FACTURAE (PHIVE_RULES_FOUNDATIONS_PARENT_POM, "phive-rules-facturae", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_FATTURAPA (PHIVE_RULES_FOUNDATIONS_PARENT_POM, "phive-rules-fatturapa", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_FINVOICE (PHIVE_RULES_FOUNDATIONS_PARENT_POM, "phive-rules-finvoice", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_KSEF (PHIVE_RULES_FOUNDATIONS_PARENT_POM, "phive-rules-ksef", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_OSA (PHIVE_RULES_FOUNDATIONS_PARENT_POM, "phive-rules-osa", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_TEAPPS (PHIVE_RULES_FOUNDATIONS_PARENT_POM, "phive-rules-teapps", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_UBL (PHIVE_RULES_FOUNDATIONS_PARENT_POM, "phive-rules-ubl", EProjectType.JAVA_LIBRARY),

  PHIVE_RULES_PARENT_POM (null,
                          EProjectOwner.PROJECT_OWNER_PHAX,
                          "phive-rules-parent-pom",
                          "phive-rules",
                          EProjectType.MAVEN_POM,
                          EHasPages.FALSE,
                          EHasWiki.FALSE,
                          "5.1.4",
                          EJDK.JDK21),
  PHIVE_RULES_BOM (PHIVE_RULES_PARENT_POM, "phive-rules-bom", EProjectType.MAVEN_POM),
  PHIVE_RULES_ALL (PHIVE_RULES_PARENT_POM, "phive-rules-all", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_BRAZIL (PHIVE_RULES_PARENT_POM, "phive-rules-brazil", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_CIUS_DK (PHIVE_RULES_PARENT_POM, "phive-rules-cius-dk", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_CIUS_PT (PHIVE_RULES_PARENT_POM, "phive-rules-cius-pt", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_CIUS_RO (PHIVE_RULES_PARENT_POM, "phive-rules-cius-ro", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_EHF (PHIVE_RULES_PARENT_POM, "phive-rules-ehf", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_EN16931 (PHIVE_RULES_PARENT_POM, "phive-rules-en16931", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_ENERGIEEFACTUUR (PHIVE_RULES_PARENT_POM, "phive-rules-energieefactuur", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_ERACUN (PHIVE_RULES_PARENT_POM, "phive-rules-eracun", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_FRANCE (PHIVE_RULES_PARENT_POM, "phive-rules-france", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_ISDOC (PHIVE_RULES_PARENT_POM, "phive-rules-isdoc", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_OIOUBL (PHIVE_RULES_PARENT_POM, "phive-rules-oioubl", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_PEPPOL (PHIVE_RULES_PARENT_POM, "phive-rules-peppol", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_PEPPOL_ITALY (PHIVE_RULES_PARENT_POM, "phive-rules-peppol-italy", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_PEPPOL_LOGISTICS (PHIVE_RULES_PARENT_POM, "phive-rules-peppol-logistics", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_PEPPOL_PINT (PHIVE_RULES_PARENT_POM, "phive-rules-peppol-pint", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_PEPPOL_TAXDATA (PHIVE_RULES_PARENT_POM, "phive-rules-peppol-taxdata", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_SERBIA (PHIVE_RULES_PARENT_POM, "phive-rules-serbia", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_SETU (PHIVE_RULES_PARENT_POM, "phive-rules-setu", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_SIMPLERINVOICING (PHIVE_RULES_PARENT_POM, "phive-rules-simplerinvoicing", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_SINGAPORE (PHIVE_RULES_PARENT_POM, "phive-rules-singapore", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_SVEFAKTURA (PHIVE_RULES_PARENT_POM, "phive-rules-svefaktura", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_TURKEY (PHIVE_RULES_PARENT_POM, "phive-rules-turkey", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_UBLBE (PHIVE_RULES_PARENT_POM, "phive-rules-ublbe", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_XRECHNUNG (PHIVE_RULES_PARENT_POM, "phive-rules-xrechnung", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_ZATCA (PHIVE_RULES_PARENT_POM, "phive-rules-zatca", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_ZUGFERD (PHIVE_RULES_PARENT_POM, "phive-rules-zugferd", EProjectType.JAVA_LIBRARY),

  PHIVE_RULES_LEGACY_PARENT_POM (null,
                                 EProjectOwner.PROJECT_OWNER_PHAX,
                                 "phive-rules-legacy-parent-pom",
                                 "phive-rules-legacy",
                                 EProjectType.MAVEN_POM,
                                 EHasPages.FALSE,
                                 EHasWiki.FALSE,
                                 "5.0.0",
                                 EJDK.JDK21),
  PHIVE_RULES_LEGACY_BOM (PHIVE_RULES_LEGACY_PARENT_POM, "phive-rules-legacy-bom", EProjectType.MAVEN_POM),
  PHIVE_RULES_ALL_LEGACY (PHIVE_RULES_LEGACY_PARENT_POM, "phive-rules-all-legacy", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_OIOUBL_LEGACY (PHIVE_RULES_LEGACY_PARENT_POM, "phive-rules-oioubl-legacy", EProjectType.JAVA_LIBRARY),
  PHIVE_RULES_PEPPOL_LEGACY (PHIVE_RULES_LEGACY_PARENT_POM, "phive-rules-peppol-legacy", EProjectType.JAVA_LIBRARY),

  DDD_PARENT_POM (null,
                  EProjectOwner.PROJECT_OWNER_PHAX,
                  "ddd-parent-pom",
                  "ddd",
                  EProjectType.MAVEN_POM,
                  EHasPages.FALSE,
                  EHasWiki.FALSE,
                  "1.0.0",
                  EJDK.JDK21),
  DDD_BOM (DDD_PARENT_POM, "ddd-bom", EProjectType.MAVEN_POM),
  DDD_MODEL (DDD_PARENT_POM, "ddd-model", EProjectType.JAVA_LIBRARY),
  DDD (DDD_PARENT_POM, "ddd", EProjectType.JAVA_LIBRARY),
  DDD_CUSTOM (DDD_PARENT_POM, "ddd-custom", EProjectType.JAVA_LIBRARY),

  KALTBLUT_PARENT_POM (null,
                       EProjectOwner.PROJECT_OWNER_PHAX,
                       "kaltblut-parent-pom",
                       "kaltblut",
                       EProjectType.MAVEN_POM,
                       EHasPages.FALSE,
                       EHasWiki.FALSE,
                       "1.1.0",
                       EJDK.JDK17),
  KALTBLUT_BOM (KALTBLUT_PARENT_POM, "kaltblut-bom", EProjectType.MAVEN_POM),
  KALTBLUT_TESTFILES (KALTBLUT_PARENT_POM, "kaltblut-testfiles", EProjectType.JAVA_LIBRARY),
  KALTBLUT_CORE (KALTBLUT_PARENT_POM, "kaltblut-core", EProjectType.JAVA_LIBRARY),
  KALTBLUT_VERAPDF (KALTBLUT_PARENT_POM, "kaltblut-verapdf", EProjectType.JAVA_LIBRARY),
  KALTBLUT_CLI (KALTBLUT_PARENT_POM, "kaltblut-cli", EProjectType.JAVA_APPLICATION),

  @HasNoBOM
  ZUGFERD_TO_PEPPOL_BIS_PARENT_POM (null,
                                    EProjectOwner.PROJECT_OWNER_PHAX,
                                    "zugferd-to-peppol-bis-parent-pom",
                                    "zugferd-to-peppol-bis",
                                    EProjectType.MAVEN_POM,
                                    EHasPages.FALSE,
                                    EHasWiki.FALSE,
                                    "2.0.0",
                                    EJDK.JDK21),
  ZUGFERD_TO_PEPPOL_BIS_LIB (ZUGFERD_TO_PEPPOL_BIS_PARENT_POM, "zugferd-to-peppol-bis-lib", EProjectType.JAVA_LIBRARY),
  ZUGFERD_TO_PEPPOL_BIS_CLI (ZUGFERD_TO_PEPPOL_BIS_PARENT_POM,
                             "zugferd-to-peppol-bis-cli",
                             EProjectType.JAVA_APPLICATION),

  @HasNoBOM
  PEPPOL_BIS_TO_ZUGFERD_PARENT_POM (null,
                                    EProjectOwner.PROJECT_OWNER_PHAX,
                                    "peppol-bis-to-zugferd-parent-pom",
                                    "peppol-bis-to-zugferd",
                                    EProjectType.MAVEN_POM,
                                    EHasPages.FALSE,
                                    EHasWiki.FALSE,
                                    "2.0.0",
                                    EJDK.JDK21),
  PEPPOL_BIS_TO_ZUGFERD_LIB (PEPPOL_BIS_TO_ZUGFERD_PARENT_POM, "peppol-bis-to-zugferd-lib", EProjectType.JAVA_LIBRARY),
  PEPPOL_BIS_TO_ZUGFERD_CLI (PEPPOL_BIS_TO_ZUGFERD_PARENT_POM,
                             "peppol-bis-to-zugferd-cli",
                             EProjectType.JAVA_APPLICATION),

  PHORM (null,
         EProjectOwner.PROJECT_OWNER_PHAX,
         "phorm",
         "phorm",
         EProjectType.JAVA_WEB_APPLICATION,
         EHasPages.FALSE,
         EHasWiki.FALSE,
         "3.1.4",
         EJDK.JDK21),
  PHORM_CLIENT (null,
                EProjectOwner.PROJECT_OWNER_PHAX,
                "phorm-client",
                "phorm-client",
                EProjectType.JAVA_LIBRARY,
                EHasPages.FALSE,
                EHasWiki.FALSE,
                "2.0.0",
                EJDK.JDK21),

  EN16931_BASICS (null,
                  EProjectOwner.PROJECT_OWNER_PHAX,
                  "en16931-basics",
                  "en16931-basics",
                  EProjectType.JAVA_LIBRARY,
                  EHasPages.FALSE,
                  EHasWiki.FALSE,
                  "1.1.0",
                  EJDK.JDK17),

  @HasNoBOM
  EN16931_CII2UBL_PARENT_POM (null,
                              EProjectOwner.PROJECT_OWNER_PHAX,
                              "en16931-cii2ubl-parent-pom",
                              "en16931-cii2ubl",
                              EProjectType.MAVEN_POM,
                              EHasPages.FALSE,
                              EHasWiki.FALSE,
                              "4.0.3",
                              EJDK.JDK17),
  EN16931_CII2UBL (EN16931_CII2UBL_PARENT_POM, "en16931-cii2ubl", EProjectType.JAVA_LIBRARY),
  EN16931_CII2UBL_CLI (EN16931_CII2UBL_PARENT_POM, "en16931-cii2ubl-cli", EProjectType.JAVA_APPLICATION),

  @HasNoBOM
  EN16931_UBL2CII_PARENT_POM (null,
                              EProjectOwner.PROJECT_OWNER_PHAX,
                              "en16931-ubl2cii-parent-pom",
                              "en16931-ubl2cii",
                              EProjectType.MAVEN_POM,
                              EHasPages.FALSE,
                              EHasWiki.FALSE,
                              "3.0.1",
                              EJDK.JDK17),
  EN16931_UBL2CII (EN16931_UBL2CII_PARENT_POM, "en16931-ubl2cii", EProjectType.JAVA_LIBRARY),
  EN16931_UBL2CII_CLI (EN16931_UBL2CII_PARENT_POM, "en16931-ubl2cii-cli", EProjectType.JAVA_APPLICATION),

  @HasNoBOM
  EN16931_PURIFIER_PARENT_POM (null,
                               EProjectOwner.PROJECT_OWNER_PHAX,
                               "en16931-purifier-parent-pom",
                               "en16931-purifier",
                               EProjectType.MAVEN_POM,
                               EHasPages.FALSE,
                               EHasWiki.FALSE,
                               "2.0.0",
                               EJDK.JDK21),
  EN16931_PURIFIER (EN16931_PURIFIER_PARENT_POM, "en16931-purifier", EProjectType.JAVA_LIBRARY),
  EN16931_PURIFIER_CLI (EN16931_PURIFIER_PARENT_POM, "en16931-purifier-cli", EProjectType.JAVA_APPLICATION),

  @HasNoBOM
  EN16931_UPDATE_PARENT_POM (null,
                             EProjectOwner.PROJECT_OWNER_PHAX,
                             "en16931-update-parent-pom",
                             "en16931-update",
                             EProjectType.MAVEN_POM,
                             EHasPages.FALSE,
                             EHasWiki.FALSE,
                             "0.9.0",
                             EJDK.JDK17),
  EN16931_UPDATE (EN16931_UPDATE_PARENT_POM, "en16931-update", EProjectType.JAVA_LIBRARY),
  EN16931_UPDATE_CLI (EN16931_UPDATE_PARENT_POM, "en16931-update-cli", EProjectType.JAVA_APPLICATION),

  PHASE4_PARENT_POM (null,
                     EProjectOwner.PROJECT_OWNER_PHAX,
                     "phase4-parent-pom",
                     "phase4",
                     EProjectType.MAVEN_POM,
                     EHasPages.FALSE,
                     EHasWiki.TRUE,
                     "4.9.3",
                     EJDK.JDK17),
  PHASE4_BOM (PHASE4_PARENT_POM, "phase4-bom", EProjectType.MAVEN_POM),
  PHASE4_LIB (PHASE4_PARENT_POM, "phase4-lib", EProjectType.JAVA_LIBRARY),
  PHASE4_PROFILE_BDEW (PHASE4_PARENT_POM, "phase4-profile-bdew", EProjectType.JAVA_LIBRARY),
  PHASE4_PROFILE_CEF (PHASE4_PARENT_POM, "phase4-profile-cef", EProjectType.JAVA_LIBRARY),
  PHASE4_PROFILE_DBNALLIANCE (PHASE4_PARENT_POM, "phase4-profile-dbnalliance", EProjectType.JAVA_LIBRARY),
  PHASE4_PROFILE_EDELIVERY2 (PHASE4_PARENT_POM, "phase4-profile-edelivery2", EProjectType.JAVA_LIBRARY),
  PHASE4_PROFILE_ENTSOG (PHASE4_PARENT_POM, "phase4-profile-entsog", EProjectType.JAVA_LIBRARY),
  PHASE4_PROFILE_EUCTP (PHASE4_PARENT_POM, "phase4-profile-euctp", EProjectType.JAVA_LIBRARY),
  PHASE4_PROFILE_HREDELIVERY (PHASE4_PARENT_POM, "phase4-profile-hredelivery", EProjectType.JAVA_LIBRARY),
  PHASE4_PROFILE_NEMHANDEL (PHASE4_PARENT_POM, "phase4-profile-nemhandel", EProjectType.JAVA_LIBRARY),
  PHASE4_PROFILE_PEPPOL (PHASE4_PARENT_POM, "phase4-profile-peppol", EProjectType.JAVA_LIBRARY),
  PHASE4_SERVER_WEBAPP (PHASE4_PARENT_POM, "phase4-server-webapp", EProjectType.JAVA_WEB_APPLICATION),
  PHASE4_TEST (PHASE4_PARENT_POM, "phase4-test", EProjectType.JAVA_WEB_APPLICATION),
  PHASE4_DYNAMIC_DISCOVERY (PHASE4_PARENT_POM, "phase4-dynamic-discovery", EProjectType.JAVA_LIBRARY),
  // Not yet published - new in phase4 5.0.0
  PHASE4_MULTIHOP (PHASE4_PARENT_POM, "phase4-multihop", EProjectType.JAVA_LIBRARY, null),
  PHASE4_BDEW_CLIENT (PHASE4_PARENT_POM, "phase4-bdew-client", EProjectType.JAVA_LIBRARY),
  PHASE4_CEF_CLIENT (PHASE4_PARENT_POM, "phase4-cef-client", EProjectType.JAVA_LIBRARY),
  PHASE4_DBNALLIANCE_CLIENT (PHASE4_PARENT_POM, "phase4-dbnalliance-client", EProjectType.JAVA_LIBRARY),
  PHASE4_DBNALLIANCE_SERVLET (PHASE4_PARENT_POM, "phase4-dbnalliance-servlet", EProjectType.JAVA_LIBRARY),
  PHASE4_DBNALLIANCE_SERVER_WEBAPP (PHASE4_PARENT_POM,
                                    "phase4-dbnalliance-server-webapp",
                                    EProjectType.JAVA_WEB_APPLICATION),
  PHASE4_EDELIVERY2_CLIENT (PHASE4_PARENT_POM, "phase4-edelivery2-client", EProjectType.JAVA_LIBRARY),
  PHASE4_ENTSOG_CLIENT (PHASE4_PARENT_POM, "phase4-entsog-client", EProjectType.JAVA_LIBRARY),
  PHASE4_EUCTP_CLIENT (PHASE4_PARENT_POM, "phase4-euctp-client", EProjectType.JAVA_LIBRARY),
  PHASE4_EUDAMED_CLIENT (PHASE4_PARENT_POM, "phase4-eudamed-client", EProjectType.JAVA_LIBRARY),
  PHASE4_HREDELIVERY_CLIENT (PHASE4_PARENT_POM, "phase4-hredelivery-client", EProjectType.JAVA_LIBRARY),
  PHASE4_HREDELIVERY_SERVLET (PHASE4_PARENT_POM, "phase4-hredelivery-servlet", EProjectType.JAVA_LIBRARY),
  PHASE4_PEPPOL_CLIENT (PHASE4_PARENT_POM, "phase4-peppol-client", EProjectType.JAVA_LIBRARY),
  PHASE4_PEPPOL_SERVLET (PHASE4_PARENT_POM, "phase4-peppol-servlet", EProjectType.JAVA_LIBRARY),
  PHASE4_PEPPOL_SERVER_WEBAPP (PHASE4_PARENT_POM, "phase4-peppol-server-webapp", EProjectType.JAVA_WEB_APPLICATION),

  // Part 17, Part 21
  PEPPOL_SHARED_UI_PARENT_POM (null,
                               EProjectOwner.PROJECT_OWNER_PHAX,
                               "peppol-shared-ui-parent-pom",
                               "peppol-shared-ui",
                               EProjectType.MAVEN_POM,
                               EHasPages.FALSE,
                               EHasWiki.FALSE,
                               "0.12.1",
                               EJDK.JDK21),
  PEPPOL_SHARED_UI_BOM (PEPPOL_SHARED_UI_PARENT_POM, "peppol-shared-ui-bom", EProjectType.MAVEN_POM),
  PEPPOL_UI_TYPES (PEPPOL_SHARED_UI_PARENT_POM, "peppol-ui-types", EProjectType.JAVA_LIBRARY),
  PEPPOL_UI (PEPPOL_SHARED_UI_PARENT_POM, "peppol-ui", EProjectType.JAVA_LIBRARY),
  PEPPOL_SHARED_API (PEPPOL_SHARED_UI_PARENT_POM, "peppol-shared-api", EProjectType.JAVA_LIBRARY),
  PEPPOL_SHARED_UI (PEPPOL_SHARED_UI_PARENT_POM, "peppol-shared-ui", EProjectType.JAVA_LIBRARY),
  PEPPOL_SHARED_VALIDATION (PEPPOL_SHARED_UI_PARENT_POM, "peppol-shared-validation", EProjectType.JAVA_LIBRARY),
  PEPPOL_SHARED_AS4 (PEPPOL_SHARED_UI_PARENT_POM, "peppol-shared-as4", EProjectType.JAVA_LIBRARY),

  PHOSS_DIRECTORY_PARENT_POM (null,
                              EProjectOwner.PROJECT_OWNER_PHAX,
                              "phoss-directory-parent-pom",
                              "phoss-directory",
                              EProjectType.MAVEN_POM,
                              EHasPages.FALSE,
                              EHasWiki.FALSE,
                              "0.20.1",
                              EJDK.JDK25),
  PHOSS_DIRECTORY_BOM (PHOSS_DIRECTORY_PARENT_POM, "phoss-directory-bom", EProjectType.MAVEN_POM),
  PHOSS_DIRECTORY_INDEXER (PHOSS_DIRECTORY_PARENT_POM, "phoss-directory-indexer", EProjectType.JAVA_LIBRARY),
  PHOSS_DIRECTORY_INDEXER_CONFORMANCE (PHOSS_DIRECTORY_PARENT_POM,
                                       "phoss-directory-indexer-conformance",
                                       EProjectType.JAVA_LIBRARY),
  PHOSS_DIRECTORY_INDEXER_LUCENE (PHOSS_DIRECTORY_PARENT_POM,
                                  "phoss-directory-indexer-lucene",
                                  EProjectType.JAVA_LIBRARY),
  PHOSS_DIRECTORY_INDEXER_OPENSEARCH (PHOSS_DIRECTORY_PARENT_POM,
                                      "phoss-directory-indexer-opensearch",
                                      EProjectType.JAVA_LIBRARY),
  PHOSS_DIRECTORY_PUBLISHER (PHOSS_DIRECTORY_PARENT_POM,
                             "phoss-directory-publisher",
                             EProjectType.JAVA_WEB_APPLICATION),

  PEPPOL_DIRECTORY_CLIENT_PARENT_POM (null,
                                      EProjectOwner.PROJECT_OWNER_PHAX,
                                      "peppol-directory-client-parent-pom",
                                      "peppol-directory-client",
                                      EProjectType.MAVEN_POM,
                                      EHasPages.FALSE,
                                      EHasWiki.FALSE,
                                      "1.0.2",
                                      EJDK.JDK17),
  PEPPOL_DIRECTORY_CLIENT_BOM (PEPPOL_DIRECTORY_CLIENT_PARENT_POM,
                               "peppol-directory-client-bom",
                               EProjectType.MAVEN_POM),
  PEPPOL_DIRECTORY_CLIENT (PEPPOL_DIRECTORY_CLIENT_PARENT_POM, "peppol-directory-client", EProjectType.JAVA_LIBRARY),
  PEPPOL_DIRECTORY_SEARCHAPI (PEPPOL_DIRECTORY_CLIENT_PARENT_POM,
                              "peppol-directory-searchapi",
                              EProjectType.JAVA_LIBRARY),
  PEPPOL_DIRECTORY_SEARCHCLIENT (PEPPOL_DIRECTORY_CLIENT_PARENT_POM,
                                 "peppol-directory-searchclient",
                                 EProjectType.JAVA_LIBRARY),

  PHOSS_SMP_PARENT_POM (null,
                        EProjectOwner.PROJECT_OWNER_PHAX,
                        "phoss-smp-parent-pom",
                        "phoss-smp",
                        EProjectType.MAVEN_POM,
                        EHasPages.FALSE,
                        EHasWiki.TRUE,
                        "8.8.1",
                        EJDK.JDK17),
  PHOSS_SMP_BOM (PHOSS_SMP_PARENT_POM, "phoss-smp-bom", EProjectType.MAVEN_POM),
  PHOSS_SMP_BACKEND (PHOSS_SMP_PARENT_POM, "phoss-smp-backend", EProjectType.JAVA_LIBRARY),
  PHOSS_SMP_BACKEND_MONGODB (PHOSS_SMP_PARENT_POM, "phoss-smp-backend-mongodb", EProjectType.JAVA_LIBRARY),
  PHOSS_SMP_BACKEND_SQL (PHOSS_SMP_PARENT_POM, "phoss-smp-backend-sql", EProjectType.JAVA_LIBRARY),
  PHOSS_SMP_BACKEND_XML (PHOSS_SMP_PARENT_POM, "phoss-smp-backend-xml", EProjectType.JAVA_LIBRARY),
  PHOSS_SMP_WEBAPP (PHOSS_SMP_PARENT_POM, "phoss-smp-webapp", EProjectType.JAVA_LIBRARY),
  PHOSS_SMP_WEBAPP_MONGODB (PHOSS_SMP_PARENT_POM, "phoss-smp-webapp-mongodb", EProjectType.JAVA_WEB_APPLICATION),
  PHOSS_SMP_WEBAPP_SQL (PHOSS_SMP_PARENT_POM, "phoss-smp-webapp-sql", EProjectType.JAVA_WEB_APPLICATION),
  PHOSS_SMP_WEBAPP_XML (PHOSS_SMP_PARENT_POM, "phoss-smp-webapp-xml", EProjectType.JAVA_WEB_APPLICATION),

  EBINTERFACE_UBL_MAPPING (null,
                           EProjectOwner.PROJECT_OWNER_AUSTRIAPRO,
                           "ebinterface-ubl-mapping",
                           "ebinterface-ubl-mapping",
                           EProjectType.JAVA_LIBRARY,
                           EHasPages.FALSE,
                           EHasWiki.FALSE,
                           "6.1.4",
                           EJDK.JDK17),
  EBINTERFACE_XRECHNUNG_MAPPING (null,
                                 EProjectOwner.PROJECT_OWNER_AUSTRIAPRO,
                                 "ebinterface-xrechnung-mapping",
                                 "ebinterface-xrechnung-mapping",
                                 EProjectType.JAVA_LIBRARY,
                                 EHasPages.FALSE,
                                 EHasWiki.FALSE,
                                 "4.0.1",
                                 EJDK.JDK21,
                                 // Branch 3.x
                                 ProjectTail.builder ().lastPublishedVersion ("3.1.0").minJDK (EJDK.JDK17).build ()),
  ERECHNUNG_WS_CLIENT (null,
                       EProjectOwner.PROJECT_OWNER_PHAX,
                       "webservice-client",
                       "erechnung.gv.at-webservice-client",
                       EProjectType.JAVA_LIBRARY,
                       EHasPages.FALSE,
                       EHasWiki.FALSE,
                       "5.1.0",
                       EJDK.JDK17),

  PHOSS_AP_PARENT_POM (null,
                       EProjectOwner.PROJECT_OWNER_PHAX,
                       "phoss-ap-parent-pom",
                       "phoss-ap",
                       EProjectType.MAVEN_POM,
                       EHasPages.FALSE,
                       EHasWiki.TRUE,
                       "0.15.1",
                       EJDK.JDK21),
  PHOSS_AP_BOM (PHOSS_AP_PARENT_POM, "phoss-ap-bom", EProjectType.MAVEN_POM),
  PHOSS_AP_API (PHOSS_AP_PARENT_POM, "phoss-ap-api", EProjectType.JAVA_LIBRARY),
  PHOSS_AP_BASIC (PHOSS_AP_PARENT_POM, "phoss-ap-basic", EProjectType.JAVA_LIBRARY),
  PHOSS_AP_CORE (PHOSS_AP_PARENT_POM, "phoss-ap-core", EProjectType.JAVA_LIBRARY),
  PHOSS_AP_DB (PHOSS_AP_PARENT_POM, "phoss-ap-db", EProjectType.JAVA_LIBRARY),
  PHOSS_AP_DIRSENDER (PHOSS_AP_PARENT_POM, "phoss-ap-dirsender", EProjectType.JAVA_LIBRARY),
  PHOSS_AP_EXTENSION_DEMO (PHOSS_AP_PARENT_POM, "phoss-ap-extension-demo", EProjectType.JAVA_APPLICATION),
  PHOSS_AP_FORWARDING (PHOSS_AP_PARENT_POM, "phoss-ap-forwarding", EProjectType.JAVA_LIBRARY),
  PHOSS_AP_OTEL (PHOSS_AP_PARENT_POM, "phoss-ap-otel", EProjectType.JAVA_LIBRARY),
  PHOSS_AP_SENTRY (PHOSS_AP_PARENT_POM, "phoss-ap-sentry", EProjectType.JAVA_LIBRARY),
  PHOSS_AP_TESTBACKEND (PHOSS_AP_PARENT_POM, "phoss-ap-testbackend", EProjectType.JAVA_APPLICATION),
  PHOSS_AP_TESTSENDER (PHOSS_AP_PARENT_POM, "phoss-ap-testsender", EProjectType.JAVA_APPLICATION),
  PHOSS_AP_VALIDATION (PHOSS_AP_PARENT_POM, "phoss-ap-validation", EProjectType.JAVA_LIBRARY),
  @IsIncludedInBOM
  PHOSS_AP_WEBAPP (PHOSS_AP_PARENT_POM, "phoss-ap-webapp", EProjectType.JAVA_APPLICATION),

  @IsPrivateRepo
  BOZOO (null,
         EProjectOwner.PROJECT_OWNER_PHAX,
         "bozoo",
         "bozoo",
         EProjectType.JAVA_WEB_APPLICATION,
         EHasPages.FALSE,
         EHasWiki.FALSE,
         null,
         EJDK.JDK17),
  @IsPrivateRepo
  PHIVE_CENTRAL_TOOLS (null,
                       EProjectOwner.PROJECT_OWNER_PHAX,
                       "phive-central-tools",
                       "phive-central-tools",
                       EProjectType.JAVA_LIBRARY,
                       EHasPages.FALSE,
                       EHasWiki.FALSE,
                       null,
                       EJDK.JDK21),
  SMP_QUERY_WEBAPP (null,
                    EProjectOwner.PROJECT_OWNER_HELGER_IT,
                    "smp-query-webapp",
                    "smp-query-webapp",
                    EProjectType.JAVA_WEB_APPLICATION,
                    EHasPages.FALSE,
                    EHasWiki.TRUE,
                    "2.0.0",
                    EJDK.JDK21),
  PEPPOL_PRACTICAL (null,
                    EProjectOwner.PROJECT_OWNER_PHAX,
                    "peppol-practical",
                    "peppol-practical",
                    EProjectType.JAVA_WEB_APPLICATION,
                    EHasPages.FALSE,
                    EHasWiki.FALSE,
                    null,
                    EJDK.JDK21),
  PHOSS_PEPPOL_MCP_SERVER (null,
                           EProjectOwner.PROJECT_OWNER_HELGER_IT,
                           "phoss-peppol-mcp-server",
                           "phoss-peppol-mcp",
                           EProjectType.JAVA_APPLICATION,
                           EHasPages.FALSE,
                           EHasWiki.FALSE,
                           "0.9.1",
                           EJDK.JDK17),

  @HasNoBOM
  PH_REDACT_PARENT_POM (null,
                        EProjectOwner.PROJECT_OWNER_PHAX,
                        "ph-redact-parent-pom",
                        "ph-redact",
                        EProjectType.MAVEN_POM,
                        EHasPages.FALSE,
                        EHasWiki.FALSE,
                        "2.0.0",
                        EJDK.JDK21),
  PH_REDACT (PH_REDACT_PARENT_POM, "ph-redact", EProjectType.JAVA_LIBRARY),
  PH_REDACT_CLI (PH_REDACT_PARENT_POM, "ph-redact-cli", EProjectType.JAVA_APPLICATION),

  PHLOX_PARENT_POM (null,
                    EProjectOwner.PROJECT_OWNER_PHAX,
                    "phlox-parent-pom",
                    "phlox",
                    EProjectType.MAVEN_POM,
                    EHasPages.FALSE,
                    EHasWiki.TRUE,
                    "0.7.0",
                    EJDK.JDK17),
  PHLOX_BOM (PHLOX_PARENT_POM, "phlox-bom", EProjectType.MAVEN_POM),
  PHLOX_API (PHLOX_PARENT_POM, "phlox-api", EProjectType.JAVA_LIBRARY),
  PHLOX_TESTFILES (PHLOX_PARENT_POM, "phlox-testfiles", EProjectType.JAVA_LIBRARY),
  PHLOX_UBL (PHLOX_PARENT_POM, "phlox-ubl", EProjectType.JAVA_LIBRARY),
  PHLOX_CII (PHLOX_PARENT_POM, "phlox-cii", EProjectType.JAVA_LIBRARY),
  PHLOX_TEMPLATE (PHLOX_PARENT_POM, "phlox-template", EProjectType.JAVA_LIBRARY),
  PHLOX_THEME (PHLOX_PARENT_POM, "phlox-theme", EProjectType.JAVA_LIBRARY),
  PHLOX_HTML (PHLOX_PARENT_POM, "phlox-html", EProjectType.JAVA_LIBRARY),
  PHLOX_PDF (PHLOX_PARENT_POM, "phlox-pdf", EProjectType.JAVA_LIBRARY),
  PHLOX_TEXT (PHLOX_PARENT_POM, "phlox-text", EProjectType.JAVA_LIBRARY),
  PHLOX_CLI (PHLOX_PARENT_POM, "phlox-cli", EProjectType.JAVA_APPLICATION),

  XSD_IMAGES (null,
              EProjectOwner.PROJECT_OWNER_PHAX,
              "xsd-images",
              "xsd-images",
              EProjectType.JAVA_APPLICATION,
              EHasPages.FALSE,
              EHasWiki.FALSE,
              "1.0.0",
              EJDK.JDK21),

  // PHOSS_AP_PRO (null,
  // EProjectOwner.PROJECT_OWNER_HELGER_IT,
  // "phoss-peppol-ap-pro",
  // "phoss-peppol-ap-pro",
  // EProjectType.JAVA_APPLICATION,
  // EHasPages.FALSE,
  // EHasWiki.FALSE,
  // null,
  // EJDK.JDK21)
  ;

  private final SimpleProject m_aProject;

  /**
   * Constructor for child projects where project name equals directory name and the last published
   * version is identical to the one of the parent project
   *
   * @param eParentProject
   *        Parent project. May not be <code>null</code>.
   * @param sProjectName
   *        Project name
   * @param eProjectType
   *        Project type
   */
  EProject (@NonNull final EProject eParentProject,
            @NonNull @Nonempty final String sProjectName,
            @NonNull final EProjectType eProjectType)
  {
    this (eParentProject, sProjectName, sProjectName, eProjectType);
  }

  EProject (@NonNull final EProject eParentProject,
            @NonNull @Nonempty final String sProjectName,
            @NonNull @Nonempty final String sProjectBaseDirName,
            @NonNull final EProjectType eProjectType)
  {
    this (eParentProject,
          sProjectName,
          sProjectBaseDirName,
          eProjectType,
          eParentProject.getLastPublishedVersionString ());
  }

  EProject (@NonNull final EProject eParentProject,
            @NonNull @Nonempty final String sProjectName,
            @NonNull final EProjectType eProjectType,
            @Nullable final String sLastPublishedVersion)
  {
    this (eParentProject, sProjectName, sProjectName, eProjectType, sLastPublishedVersion);
  }

  /**
   * Constructor for child projects where project name equals directory name
   *
   * @param eParentProject
   *        Parent project. May not be <code>null</code>.
   * @param sProjectName
   *        Project name
   * @param eProjectType
   *        Project type
   * @param sLastPublishedVersion
   *        Last published version
   */
  EProject (@NonNull final EProject eParentProject,
            @NonNull @Nonempty final String sProjectName,
            @NonNull @Nonempty final String sProjectBaseDirName,
            @NonNull final EProjectType eProjectType,
            @Nullable final String sLastPublishedVersion)
  {
    // Project name equals project base directory name
    this (eParentProject,
          eParentProject.getProjectOwner (),
          sProjectName,
          sProjectBaseDirName,
          eProjectType,
          EHasPages.FALSE,
          EHasWiki.FALSE,
          sLastPublishedVersion,
          eParentProject.getMinimumJDKVersion ());
  }

  /**
   * Most generic constructor.
   *
   * @param eParentProject
   *        Parent project. May be <code>null</code>.
   * @param sProjectName
   *        Project name as stated in the POM.xml
   * @param sProjectBaseDirName
   *        Project base directory name
   * @param eProjectType
   *        Project type
   * @param eHasPagesProject
   *        Has pages?
   * @param eHasWikiProject
   *        Has wiki?
   * @param sLastPublishedVersion
   *        Last published version number
   * @param eMinJDK
   *        Minimum JDK version to use
   * @param aTails
   *        The tail trains of this project. Only to be provided for root projects - modules inherit
   *        the tails of their parent project.
   */
  EProject (@Nullable final EProject eParentProject,
            @NonNull final EProjectOwner eProjectOwner,
            @NonNull @Nonempty final String sProjectName,
            @NonNull @Nonempty final String sProjectBaseDirName,
            @NonNull final EProjectType eProjectType,
            @NonNull final EHasPages eHasPagesProject,
            @NonNull final EHasWiki eHasWikiProject,
            @Nullable final String sLastPublishedVersion,
            @NonNull final EJDK eMinJDK,
            final ProjectTail... aTails)
  {
    final boolean bIsGitLab;
    try
    {
      final Field aField = EProject.class.getField (name ());
      bIsGitLab = aField.isAnnotationPresent (IsGitLab.class);
    }
    catch (final Exception ex)
    {
      throw new IllegalStateException (ex);
    }
    final boolean bIsPrivateRepo;
    try
    {
      final Field aField = EProject.class.getField (name ());
      bIsPrivateRepo = aField.isAnnotationPresent (IsPrivateRepo.class);
    }
    catch (final Exception ex)
    {
      throw new IllegalStateException (ex);
    }
    final boolean bIsExcludedFromBOM;
    final boolean bIsIncludedInBOM;
    final boolean bHasNoBOM;
    try
    {
      final Field aField = EProject.class.getField (name ());
      bIsExcludedFromBOM = aField.isAnnotationPresent (IsExcludedFromBOM.class);
      bIsIncludedInBOM = aField.isAnnotationPresent (IsIncludedInBOM.class);
      bHasNoBOM = aField.isAnnotationPresent (HasNoBOM.class);
    }
    catch (final Exception ex)
    {
      throw new IllegalStateException (ex);
    }
    m_aProject = new SimpleProject (bIsGitLab ? EHostingPlatform.GITLAB : EHostingPlatform.GITHUB,
                                    eParentProject,
                                    eProjectOwner,
                                    sProjectName,
                                    eProjectType,
                                    new File (eParentProject != null ? eParentProject.getBaseDir ()
                                                                     : eProjectOwner.getLocalGitDir (),
                                              sProjectBaseDirName),
                                    EIsDeprecated.FALSE,
                                    eHasPagesProject,
                                    eHasWikiProject,
                                    sLastPublishedVersion,
                                    eMinJDK,
                                    new CommonsArrayList <> (aTails),
                                    bIsPrivateRepo,
                                    bIsExcludedFromBOM,
                                    bIsIncludedInBOM,
                                    bHasNoBOM);
  }

  public boolean isPhProject ()
  {
    return true;
  }

  @NonNull
  public EHostingPlatform getHostingPlatform ()
  {
    return m_aProject.getHostingPlatform ();
  }

  @Nullable
  public IProject getParentProject ()
  {
    return m_aProject.getParentProject ();
  }

  @NonNull
  @Nonempty
  public EProjectOwner getProjectOwner ()
  {
    return m_aProject.getProjectOwner ();
  }

  @NonNull
  @Nonempty
  public String getProjectName ()
  {
    return m_aProject.getProjectName ();
  }

  @NonNull
  public EProjectType getProjectType ()
  {
    return m_aProject.getProjectType ();
  }

  @NonNull
  public File getBaseDir ()
  {
    return m_aProject.getBaseDir ();
  }

  @NonNull
  @Nonempty
  public String getFullBaseDirName ()
  {
    return m_aProject.getFullBaseDirName ();
  }

  @NonNull
  public EJDK getMinimumJDKVersion ()
  {
    return m_aProject.getMinimumJDKVersion ();
  }

  @NonNull
  @Nonempty
  public String getMavenGroupID ()
  {
    return m_aProject.getMavenGroupID ();
  }

  @NonNull
  @Nonempty
  public String getMavenArtifactID ()
  {
    return m_aProject.getMavenArtifactID ();
  }

  public boolean isDeprecated ()
  {
    return m_aProject.isDeprecated ();
  }

  public boolean hasPagesProject ()
  {
    return m_aProject.hasPagesProject ();
  }

  public boolean hasWikiProject ()
  {
    return m_aProject.hasWikiProject ();
  }

  public String getLastPublishedVersionString ()
  {
    return m_aProject.getLastPublishedVersionString ();
  }

  @Nullable
  public Version getLastPublishedVersion ()
  {
    return m_aProject.getLastPublishedVersion ();
  }

  @NonNull
  @ReturnsMutableCopy
  public ICommonsList <ProjectTail> getAllTails ()
  {
    return m_aProject.getAllTails ();
  }

  public boolean isGitHubPrivate ()
  {
    return m_aProject.isGitHubPrivate ();
  }

  public boolean isExcludedFromBOM ()
  {
    return m_aProject.isExcludedFromBOM ();
  }

  public boolean isIncludedInBOM ()
  {
    return m_aProject.isIncludedInBOM ();
  }

  public boolean hasNoBOM ()
  {
    return m_aProject.hasNoBOM ();
  }

  public int compareTo (@NonNull final IProject aProject)
  {
    return m_aProject.compareTo (aProject);
  }
}
