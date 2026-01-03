import static com.kms.katalon.core.checkpoint.CheckpointFactory.findCheckpoint
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import static com.kms.katalon.core.testdata.TestDataFactory.findTestData
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import static com.kms.katalon.core.testobject.ObjectRepository.findWindowsObject
import com.kms.katalon.core.checkpoint.Checkpoint as Checkpoint
import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.model.FailureHandling as FailureHandling
import com.kms.katalon.core.testcase.TestCase as TestCase
import com.kms.katalon.core.testdata.TestData as TestData
import com.kms.katalon.core.testobject.TestObject as TestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import internal.GlobalVariable as GlobalVariable
import groovy.json.JsonSlurper
import com.kms.katalon.core.configuration.RunConfiguration

String projectDir = RunConfiguration.getProjectDir()
String jsonFilePath = projectDir + '/dataJSON/account.json'
def jsonSlurper = new JsonSlurper()
def dataAkun = jsonSlurper.parse(new File(jsonFilePath))

String userAdmin = dataAkun.username
String passAdmin = dataAkun.password

WebUI.openBrowser('')


WebUI.navigateToUrl(GlobalVariable.base_url + '/auth/login')


WebUI.maximizeWindow()

WebUI.setText(findTestObject('Object Repository/Frontend/Login/fieldUsername'), userAdmin)

WebUI.setText(findTestObject('Object Repository/Frontend/Login/fieldPassword'), passAdmin)

WebUI.click(findTestObject('Object Repository/Frontend/Login/ButtonLogin'))

WebUI.delay(3)


String currentUrl = WebUI.getUrl()

if (!currentUrl.contains('login')) {
    println('STATUS: Login Berhasil! Sekarang ada di halaman: ' + currentUrl)
} else {
    println('STATUS: Login Gagal atau masih di halaman login.')
    
}
