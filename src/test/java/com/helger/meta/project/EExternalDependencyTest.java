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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Test class for class {@link EExternalDependency}.
 *
 * @author Philip Helger
 */
public final class EExternalDependencyTest
{
  @Test
  public void testTails ()
  {
    final EExternalDependency e = EExternalDependency.ECLIPSE_JDT_CORE_11;
    assertTrue (e.hasTails ());
    assertEquals (1, e.getAllTails ().size ());
    assertEquals ("3.48.0", e.getLatestVersionStringForJDK (EJDK.JDK25));
    assertEquals ("3.47.0", e.getLatestVersionStringForJDK (EJDK.JDK21));
    assertEquals ("3.47.0", e.getLatestVersionStringForJDK (EJDK.JDK17));
    assertNull (e.getLatestVersionStringForJDK (EJDK.JDK11));
    assertNull (e.getLatestVersionForJDK (EJDK.JDK11));

    // Without tails only the tip is relevant
    final EExternalDependency e2 = EExternalDependency.ECLIPSE_CORE_RUNTIME2;
    assertFalse (e2.hasTails ());
    assertEquals ("3.35.100", e2.getLatestVersionStringForJDK (EJDK.JDK17));
    assertNull (e2.getLatestVersionStringForJDK (EJDK.JDK11));

    // Tails are inherited by derived constants
    assertEquals (EExternalDependency.ECLIPSELINK4_CORE.getAllTails (),
                  EExternalDependency.ECLIPSELINK4_JPA.getAllTails ());
  }

  @Test
  public void testAllTailsBelowTipAndOlderJDK ()
  {
    for (final EExternalDependency e : EExternalDependency.values ())
      for (final ProjectTail aTail : e.getAllTails ())
      {
        assertTrue (e.name (), aTail.getLastPublishedVersion ().isLT (e.getLastPublishedVersion ()));
        assertTrue (e.name (),
                    aTail.minimumJDKVersion ().getMajor () < e.getMinimumJDKVersion ().getMajor ());
      }
  }
}
