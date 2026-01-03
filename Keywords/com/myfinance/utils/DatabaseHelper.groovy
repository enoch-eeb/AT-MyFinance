package com.myfinance.utils

import static com.kms.katalon.core.checkpoint.CheckpointFactory.findCheckpoint
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import static com.kms.katalon.core.testdata.TestDataFactory.findTestData
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import static com.kms.katalon.core.testobject.ObjectRepository.findWindowsObject

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.checkpoint.Checkpoint
import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testcase.TestCase
import com.kms.katalon.core.testdata.TestData
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.windows.keyword.WindowsBuiltinKeywords as Windows
import java.sql.Driver
import groovy.sql.Sql
import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.util.KeywordUtil
import internal.GlobalVariable

public class DatabaseHelper {

	/**
	 * Fungsi 1: Buka Koneksi (Baca dari Global Variable)
	 */
	@Keyword
	public static Sql connectDB() {
		try {
			// Mengambil value dari Profile/Global Variable
			String url  = GlobalVariable.DB_URL
			String user = GlobalVariable.DB_USER
			String pass = GlobalVariable.DB_PASS
			String driver = GlobalVariable.DB_DRIVER
			
			return Sql.newInstance(url, user, pass, driver)
			
		} catch (Exception e) {
			KeywordUtil.markFailedAndStop("GAGAL KONEK DB (Cek Profile): " + e.getMessage())
		}
	}

	/**
	 * Fungsi 2: Tutup Koneksi
	 */
	@Keyword
	public static void closeDB(Sql sql) {
		if (sql != null) {
			sql.close()
		}
	}

	/**
	 * Fungsi 3: Ambil Saldo User (Hitung Realtime Income - Expense)
	 */
	@Keyword
	public static BigDecimal getSaldoUser(int userId) {
		Sql sql = connectDB()
		try {
			//query hitung saldo income dikurang expense
			String query = """
				SELECT 
				    COALESCE(SUM(
				        CASE 
				            WHEN c.type = 'income' THEN t.amount
				            WHEN c.type = 'expense' THEN -t.amount
				            ELSE 0 
				        END
				    ), 0) AS current_balance
				FROM transactions t
				JOIN categories c ON t.category_id = c.id
				WHERE t.user_id = ${userId}
			"""
			
			def row = sql.firstRow(query)
			
			//return current_balance hasil kalkulasi query
			return (row.current_balance != null) ? row.current_balance : BigDecimal.ZERO
			
		} catch (Exception e) {
			KeywordUtil.markFailed("Error Get Saldo: " + e.getMessage())
			return BigDecimal.ZERO
		} finally {
			closeDB(sql)
		}
	}
	
	/**
	 * Fungsi 4: Cari User ID berdasarkan Email
	 */
	@Keyword
	public static int getUserIdByEmail(String email) {
		Sql sql = connectDB()
		try {
			//query select id by email
			def row = sql.firstRow("SELECT id FROM users WHERE email = '" + email + "'")
			
			if (row == null) {
				KeywordUtil.markFailedAndStop("User dengan email " + email + " tidak ditemukan di DB!")
			}
			
			//kembalikan id sebagai integer
			return row.id
			
		} catch (Exception e) {
			KeywordUtil.markFailed("Error Get User ID: " + e.getMessage())
			return 0
		} finally {
			closeDB(sql)
		}
	}
	
}
