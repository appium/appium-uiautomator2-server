/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.appium.uiautomator2.core;

import android.view.accessibility.AccessibilityNodeInfo;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.EnumSet;

import io.appium.uiautomator2.model.settings.EnforceXpath1;
import io.appium.uiautomator2.model.settings.LimitXpathContextScope;
import io.appium.uiautomator2.model.settings.Settings;
import io.appium.uiautomator2.utils.Attribute;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class AccessibilityNodeInfoDumperTests {
    @Test
    public void shouldPreserveIndexedMatchesAcrossDumps() {
        boolean enforce = Settings.get(EnforceXpath1.class).getValue();
        boolean limit = Settings.get(LimitXpathContextScope.class).getValue();
        try {
            Settings.get(LimitXpathContextScope.class).update(true);
            for (boolean xpath1 : new boolean[]{true, false}) {
                Settings.get(EnforceXpath1.class).update(xpath1);
                AccessibilityNodeInfo first = button();
                AccessibilityNodeInfo second = button();
                AccessibilityNodeInfo root = mock(AccessibilityNodeInfo.class);
                when(root.getClassName()).thenReturn("Group");
                when(root.getChildCount()).thenReturn(2);
                when(root.getChild(0)).thenReturn(first);
                when(root.getChild(1)).thenReturn(second);
                AccessibilityNodeInfoDumper dumper = new AccessibilityNodeInfoDumper(
                        root, EnumSet.of(Attribute.TEXT));
                String xml = dumper.dumpToXml();
                String query = ".//Outer.Button[@text=\"日本語 & <'?>\"]";
                assertEquals(Arrays.asList(first, second), dumper.findNodes(query, true).getAll());
                assertSame(second, dumper.findNodes("(" + query + ")[2]", false).getFirst());
                assertSame(first, dumper.findNodes(
                        ".//Outer.Button[2]/preceding-sibling::*[1]", false).getFirst());
                assertEquals(xml, dumper.dumpToXml());
            }
        } finally {
            Settings.get(EnforceXpath1.class).update(enforce);
            Settings.get(LimitXpathContextScope.class).update(limit);
        }
    }

    private static AccessibilityNodeInfo button() {
        AccessibilityNodeInfo node = mock(AccessibilityNodeInfo.class);
        when(node.isVisibleToUser()).thenReturn(true);
        when(node.getClassName()).thenReturn("Outer$Button");
        when(node.getText()).thenReturn("日本語 & <'\u0001>");
        return node;
    }
}
