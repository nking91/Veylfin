// SPDX-License-Identifier: GPL-3.0-only
package local.privacy.control;
public final class LanguageTest {
    public static void main(String[] args){
        for(String system:new String[]{"ru","en","cs"}){
            for(String choice:new String[]{"","ru","en",""}){
                UiLanguage.english=UiLanguage.useEnglish(choice,system);
                boolean ru=choice.equals("ru")||(choice.isEmpty()&&system.equals("ru"));
                if(!UiLanguage.tr("Русский","English").equals(ru?"Русский":"English"))
                    throw new AssertionError(system+" / "+choice);
            }
        }
        System.out.println("Language selection and reset: 12 checks passed");
    }
}
