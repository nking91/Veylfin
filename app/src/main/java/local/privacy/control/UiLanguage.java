// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;
final class UiLanguage {
    static volatile boolean english;
    static boolean useEnglish(String selected,String system){
        return !"ru".equals(selected.isEmpty()?system:selected);
    }
    static String tr(String ru, String en){ return english ? en : ru; }
}
