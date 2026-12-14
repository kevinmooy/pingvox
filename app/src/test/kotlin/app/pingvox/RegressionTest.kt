package app.pingvox

import org.junit.Test

class RegressionTest {
    @Test fun notificationRules() = RulesTest.main(emptyArray())
    @Test fun palettesAndVoicePreview() = UiThemeTest.main(emptyArray())
    @Test fun updatePolicy() = AppUpdateTest.main(emptyArray())
}
