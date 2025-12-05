package com.prtech.pdna;

import static org.junit.Assert.assertNotEquals;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Properties;

import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;

import org.apache.logging.log4j.Logger;
import org.junit.Ignore;
import org.junit.Test;

import com.google.gson.JsonIOException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.prtech.svarog.SvConf;
import com.prtech.svarog.SvException;
import com.prtech.svarog.SvLink;
import com.prtech.svarog.SvParameter;
import com.prtech.svarog.SvReader;
import com.prtech.svarog.SvSecurity;
import com.prtech.svarog.SvUtil;
import com.prtech.svarog.SvWriter;
import com.prtech.svarog.svCONST;
import com.prtech.svarog_common.DbDataArray;
import com.prtech.svarog_common.DbDataObject;

import configuration.installer.AssetTypeInstaller;
import configuration.installer.CoordinatesInstaller;
import configuration.installer.InstallOrgUnits;
import configuration.installer.LocaleInstaller;
import configuration.installer.LocationInstaller;
import junit.framework.Assert;

public class TEST_DAL {

	static final Logger log4j = SvConf.getLogger(TEST_DAL.class);

	static String getUserSessionIdForTestPurpose() {
		String sessionId = VC.EMPTY_STRING;
		try (@SuppressWarnings("deprecation")
		SvSecurity svc = new SvSecurity();) {
			String userName = "T.ADMIN";
			String password = "welcome13";
			sessionId = svc.logon(userName, SvUtil.getMD5(password));
		} catch (Exception e) {
			log4j.error(e);
		}
		return sessionId;
	}

	static String getUserSessionIdForTestPurposeRegistrator(String username, String password) {
		String sessionId = VC.EMPTY_STRING;
		try (@SuppressWarnings("deprecation")
		SvSecurity svc = new SvSecurity();) {
			sessionId = svc.logon(username, SvUtil.getMD5(password));
		} catch (Exception e) {
			log4j.error(e);
		}
		return sessionId;
	}

	public static void fillMultivaluedMapFromFile(String path, MultivaluedMap<String, String> formVals)
			throws SvException, IOException {
		BufferedReader reader = null;
		try {
			File file = new File(path);
			reader = new BufferedReader(new FileReader(file));
			String line = "";
			while ((line = reader.readLine()) != null) {
				String[] parts = line.split(":");
				String key = parts[0];
				String value = "";
				if (parts.length > 2) {
					for (String part : parts) {
						if (part != parts[parts.length - 1]) {
							value = value + part.trim();
						}
					}
				} else {
					value = parts[1].trim();
				}
				formVals.add(key, value);
			}
		} catch (Exception e) {
			System.out.println("Error Found: " + e.getMessage());
		} finally {
			if (reader != null) {
				reader.close();
			}
		}
		System.out.println("Map filled");
	}

	@Ignore
	@Test
	public void testValidationLocation() {
		try (SvReader svr = new SvReader(getUserSessionIdForTestPurpose())) {
			Validations val = new Validations();
			DbDataObject dboDisasterClaim = svr.getObjectById(23096L, SvReader.getTypeIdByName(VC.DISASTER_CLAIM),
					null);
			Boolean locationMatch = val.checkIfClaimLocationIsSubordineOfDisasterLocation(dboDisasterClaim, svr);
			System.out.println(locationMatch);
		} catch (SvException e) {
			log4j.error(e);
		}
	}

	@Test
	public void testGetDependentDropdownCustom() {
		try (SvReader svr = new SvReader(getUserSessionIdForTestPurpose())) {
			WsPdna wsp = new WsPdna();
			Response res = wsp.getDependentDropdownCustom(getUserSessionIdForTestPurpose(), VC.LOCATION, "02", null);
			System.out.println(res);
		} catch (SvException e) {
			log4j.error(e);
		}
	}

	@Test
	public void testInvalidateEntities() throws Exception {
		SvReader svr = null;
		try {
			svr = new SvReader(getUserSessionIdForTestPurpose());
			String token = getUserSessionIdForTestPurpose();
			WsPdna wsp = new WsPdna();
			MultivaluedMap<String, String> formVals = new MultivaluedHashMap<String, String>();
			formVals.add("objectId", "29123");
			Response res = wsp.invalidateEntities(token, formVals, null);
			System.out.println(res);
		} catch (SvException e) {
			log4j.error(e);
		}
	}

	@Test
	public void testGetIndicatorsWithMultipleFilters() throws Exception {
		SvReader svr = null;
		try {
			svr = new SvReader(getUserSessionIdForTestPurpose());
			String token = getUserSessionIdForTestPurpose();
			WsPdna wsp = new WsPdna();
			MultivaluedMap<String, String> formVals = new MultivaluedHashMap<String, String>();
			formVals.add("ANNUAL_CROPS", "false");
			formVals.add("PERRENIAL_CROPS", "false");
			formVals.add("LIVESTOCK", "false");
			formVals.add("AQUACULTURE", "false");
			formVals.add("FORESTRY", "false");
			formVals.add("ITEMS", "false");
			formVals.add("CALC_NUMBER", "19981000000010");
			Response res = wsp.getIndicatorsWithMultipleFilters(token, formVals, null);
			System.out.println(res);
		} catch (SvException e) {
			log4j.error(e);
		}
	}

	@Test
	public void getAllDisasterClaimsWithMultipleFilters() throws SvException {
		// String token = getUserSessionIdForTestPurposeRegistrator(VC.T_REGISTRATOR,
		// "pdna2024");
		String token = getUserSessionIdForTestPurpose();
		SvReader svr = new SvReader(token);
		MultivaluedMap<String, String> formVals = new MultivaluedHashMap<String, String>();
		formVals.add(VC.DATE_FROM, "2024-08-05");
		formVals.add(VC.DATE_TO, "2024-12-31");
		formVals.add("TABLE_NAME", "DISASTER");
		WsPdna wspnda = new WsPdna();
		Response resp = wspnda.getDisasterClaimsWithMultipleFiltersOrgUnit(token, formVals, null);
		System.out.println(resp.getEntity().toString());
	}

	@Test
	public void testGetAllOrgUnitsPerUser() throws SvException {
		String token = getUserSessionIdForTestPurpose();
		WsPdna wspnda = new WsPdna();
		Response resp = wspnda.getAllOrgUnitsPerUser(token, 46207L, null);
		System.out.println(resp.getEntity().toString());

	}

	@Test
	public void testValuateIndicators() throws SvException {
		String token = getUserSessionIdForTestPurpose();
		WsPdna wsp = new WsPdna();
		wsp.valuateIndicators(token, 28345L, null);
	}

	@Test
	public void testInvalidateDisaster() throws Exception {
		SvReader svr = null;
		try {
			svr = new SvReader(getUserSessionIdForTestPurpose());
			String token = getUserSessionIdForTestPurpose();
			WsPdna wsp = new WsPdna();
			MultivaluedMap<String, String> formVals = new MultivaluedHashMap<String, String>();
			formVals.add("objIds", "30384");
			Response res = wsp.invalidateDisaster(token, formVals, null);
			System.out.println(res);
		} catch (SvException e) {
			log4j.error(e);
		}
	}

	@Test
	public void testGetTableFieldList() throws Exception {
		SvReader svr = null;
		try {
			svr = new SvReader(getUserSessionIdForTestPurpose());
			String token = getUserSessionIdForTestPurpose();
			WsPdna wsp = new WsPdna();
			Response res = wsp.getTableFieldList(token, "ENTITY", "legal", null);
			System.out.println(res);
		} catch (SvException e) {
			log4j.error(e);
		}
	}

	@Test
	public void testImportLocationsIntoDB() throws SvException, IOException {
		String path = "configuration\\locations-kyrg.csv";
		try (SvReader svr = new SvReader(getUserSessionIdForTestPurpose()); SvWriter svw = new SvWriter(svr)) {
			LocationInstaller locInst = new LocationInstaller();
			locInst.importLocationsFromCSV(path, svr, svw, true);
			log4j.info("success");
		} catch (SvException e) {
			log4j.error(e);
		}
	}

	@Test
	public void testValuate() throws SvException {
		String sessionId = getUserSessionIdForTestPurpose();
		WsPdna wspnda = new WsPdna();
		MultivaluedMap<String, String> formVals = new MultivaluedHashMap<String, String>();
		formVals.add("objectId", "52851,52367,52364");
		wspnda.valuate(sessionId, 52362L, formVals, null);
	}

	@Test
	public void testRegisterAssetClaim() throws SvException, IOException {
		String sessionId = getUserSessionIdForTestPurpose();
		WsPdna wspdna = new WsPdna();
		String path = "C:\\Users\\Mihai\\OneDrive\\Desktop\\JsonSource.txt";
		MultivaluedMap<String, String> formVals = new MultivaluedHashMap<String, String>();
		fillMultivaluedMapFromFile(path, formVals);
		wspdna.registerAssetClaim(sessionId, 22392L, 0L, formVals, null);
	}

	@Test
	public void testRegisterAssetType() throws SvException, IOException {
		String sessionId = getUserSessionIdForTestPurpose();
		WsPdna wspdna = new WsPdna();
		String path = "C:\\Users\\Mihai\\OneDrive\\Desktop\\JsonSource.txt";
		MultivaluedMap<String, String> formVals = new MultivaluedHashMap<String, String>();
		fillMultivaluedMapFromFile(path, formVals);
		wspdna.registerAssetType(sessionId, 0L, formVals, null);
	}

	@Test
	public void testRegisterCld() throws SvException, IOException {
		String sessionId = getUserSessionIdForTestPurpose();
		WsPdna wspdna = new WsPdna();
		String path = "C:\\Users\\Mihai\\OneDrive\\Desktop\\JsonSource.txt";
		MultivaluedMap<String, String> formVals = new MultivaluedHashMap<String, String>();
		fillMultivaluedMapFromFile(path, formVals);
		wspdna.registerCld(sessionId, 48963L, formVals, null);
	}

	@Test
	public void testGetDependentDropdown() {
		try (SvReader svr = new SvReader(getUserSessionIdForTestPurpose())) {
			WsPdna wsp = new WsPdna();
			Response res = wsp.getDependentDropdown(getUserSessionIdForTestPurpose(), VC.LOCATION, "02020707");
			System.out.println(res);
		} catch (SvException e) {
			log4j.error(e);
		}
	}

	@Test
	public void testRegisterDisasterClaim() throws IOException, SvException {
		String sessionId = getUserSessionIdForTestPurpose();
		WsPdna wsp = new WsPdna();
		String path = "C:\\Users\\Mihai\\OneDrive\\Desktop\\JsonSource.txt";
		MultivaluedMap<String, String> formVals = new MultivaluedHashMap<String, String>();
		fillMultivaluedMapFromFile(path, formVals);
		Response res = wsp.registerDisasterClaim(sessionId, 0L, formVals, null);
		System.out.println(res);
	}

	@Test
	public void testImportLocaleIntoDB() throws SvException, IOException {
		try (SvReader svr = new SvReader(getUserSessionIdForTestPurpose()); SvWriter svw = new SvWriter(svr)) {
			LocaleInstaller locInst = new LocaleInstaller();
			locInst.createLocaleIfNotExist("Kirghiz, Kyrgyz", "Kyrgyzstan", "ky_KY", svr, svw, true);
			log4j.info("success");
		} catch (SvException e) {
			log4j.error(e);
		}
	}

	@Test
	public void testAddCoordinatesToLocationsIntoDB() throws SvException, IOException {
		String path = "configuration\\coordinates-kyrg.csv";
		try (SvReader svr = new SvReader(getUserSessionIdForTestPurpose()); SvWriter svw = new SvWriter(svr)) {
			CoordinatesInstaller coordInst = new CoordinatesInstaller();
			coordInst.importCoordinatesToLocationsFromCSV(path, svr, svw, true);
			log4j.info("success");
		} catch (SvException e) {
			log4j.error(e);
		}
	}

	@Test
	public void testRegisterDisaster() throws SvException, IOException {
		String sessionId = getUserSessionIdForTestPurpose();
		WsPdna wsp = new WsPdna();
		MultivaluedMap<String, String> formVals = new MultivaluedHashMap<String, String>();
		String path = "/home/mihail/Desktop/jsonSource.txt";
		fillMultivaluedMapFromFile(path, formVals);
		Response resp = wsp.registerDisaster(sessionId, 51673L, formVals, null);
		System.out.println(resp.getEntity().toString());
	}

	@Test
	public void testGetTableJsonSchema() {
		String sessionId = getUserSessionIdForTestPurpose();
		WsPdna wsp = new WsPdna();
		Response resp = wsp.getTableJSONSchema(sessionId, "CLD_BASIC", "48827", null);
		System.out.println(resp.getEntity().toString());
	}

	@Test
	public void getTableFormData() {
		String sessionId = getUserSessionIdForTestPurpose();
		MultivaluedMap<String, String> formVals = new MultivaluedHashMap<String, String>();
		formVals.add("ASSET_CLAIM_ID", "48827");
		WsPdna wsp = new WsPdna();
		Response resp = wsp.getTableFormData(sessionId, 48963L, "CLD_BASIC", formVals, null);
		System.out.println(resp.getEntity().toString());
	}

	@Test
	public void getAssetClaimsByDisasterClaim() {
		String sessionId = getUserSessionIdForTestPurpose();
		WsPdna wsp = new WsPdna();
		Long parentId = 28608L;
		String objectName = VC.ASSET_CLAIM;
		wsp.switchSessionLocale(sessionId, "ky_KY", null);
		wsp.getAssetClaimsByDisasterClaim(sessionId, parentId, objectName, 100, VC.PKID, null);
	}

	@Test
	public void getLocationFullNameWithLocale() throws SvException {
		String sessionId = getUserSessionIdForTestPurpose();
		WsPdna wsp = new WsPdna();
		wsp.switchSessionLocale(sessionId, "ky_KY", null);
		SvReader svr = new SvReader(sessionId);
		String str = new DbReader().findLocationFullNameWithLocale(19156L, "ky_KY", svr);
		System.out.println(str);
	}

	@Test
	public void castObjectToBigDecimal() {
		Object obj = 0.00;
		BigDecimal bgd = getBigDecimal(obj);
		System.out.println(bgd);
	}

	public static BigDecimal getBigDecimal(Object value) {
		BigDecimal ret = null;
		if (value != null) {
			if (value instanceof BigDecimal) {
				ret = (BigDecimal) value;
			} else if (value instanceof String) {
				ret = new BigDecimal((String) value);
			} else if (value instanceof BigInteger) {
				ret = new BigDecimal((BigInteger) value);
			} else if (value instanceof Number) {
				ret = new BigDecimal(((Number) value).doubleValue());
			} else {
				throw new ClassCastException("Not possible to coerce [" + value + "] from class " + value.getClass()
						+ " into a BigDecimal.");
			}
		}
		return ret;
	}

	@Test
	public void testGetCalculations() {
		String sessionId = getUserSessionIdForTestPurpose();
		WsPdna wsp = new WsPdna();
		MultivaluedMap<String, String> formVals = new MultivaluedHashMap<String, String>();
		formVals.add("objectId", "52323,52351,52349,52348,52347,52346,52345,52344,52335,52340,52339");
		Response resp = wsp.getCalculations(sessionId, 52362L, formVals, null);
		System.out.println(resp.getEntity().toString());
	}

	@Test
	public void testImportOrgUnits() throws SvException {
		String sessionId = getUserSessionIdForTestPurpose();
		InstallOrgUnits object = new InstallOrgUnits();
		SvReader svr = new SvReader(sessionId);
		SvWriter svw = new SvWriter(svr);
		object.importOrganizationalUnit(svr, svw, true);
	}

	@Test
	public void testConfig() throws SvException {
		try (SvReader svr = new SvReader(getUserSessionIdForTestPurpose());
				SvWriter svw = new SvWriter(svr);
				SvSecurity svc = new SvSecurity(svw);
				SvParameter svp = new SvParameter(svw);
				SvLink svl = new SvLink(svr);) {
			DbReader dbr = new DbReader();
			DbWriter dbw = new DbWriter();
			DatabaseCustomCongifuration dcc = new DatabaseCustomCongifuration();
			// dcc.createUsersAndGroups(dbw, svr, svw);
			dcc.installACLpermissionsForUserGroups(true, dbr, dbw, svr, svw, svc);
		}
	}

	@Test
	public void testAttachPermission() {
		try (SvReader svr = new SvReader(getUserSessionIdForTestPurpose());
				SvWriter svw = new SvWriter(svr);
				SvSecurity svc = new SvSecurity(svw);
				SvParameter svp = new SvParameter(svw);
				SvLink svl = new SvLink(svr);) {
			DatabaseCustomCongifuration ut = new DatabaseCustomCongifuration();
			UserManager um = new UserManager();
			DbDataObject dboGroup = um.searchUserGroupInDb(svCONST.OBJECT_TYPE_GROUP, VC.USERS, VC.REPORTS, svr);
			ut.attachPermissions(dboGroup, "User group custom",
					new ArrayList<String>(Arrays.asList("DL_INDICATORS.READ")), true, svr, svc);
			log4j.info("success");
		} catch (SvException e) {
			log4j.error(e);
		}
	}

	@Test
	public void testRevokePermission() {
		try (SvReader svr = new SvReader(getUserSessionIdForTestPurpose());
				SvWriter svw = new SvWriter(svr);
				SvSecurity svc = new SvSecurity(svw);
				SvParameter svp = new SvParameter(svw);
				SvLink svl = new SvLink(svr);) {
			DatabaseCustomCongifuration ut = new DatabaseCustomCongifuration();
			UserManager um = new UserManager();
			DbDataObject dboGroup = um.searchUserGroupInDb(svCONST.OBJECT_TYPE_GROUP, VC.USERS, VC.REGISTRATORS, svr);
			ut.revokePermissions(dboGroup, "User group custom",
					new ArrayList<String>(Arrays.asList("DL_INDICATORS.READ")), true, svr, svc);
			log4j.info("success");
		} catch (SvException e) {
			log4j.error(e);
		}
	}

	@Test
	public void testAttachOrgUnit() throws JsonIOException, JsonSyntaxException, FileNotFoundException {
		String sessionId = getUserSessionIdForTestPurpose();
		JsonParser parser = new JsonParser();
		Object objects = parser.parse(new FileReader("C:\\Users\\Mihai\\OneDrive\\Desktop\\JsonSource.txt"));
		JsonObject jsonObject = (JsonObject) objects;
		String json = jsonObject.toString();
		MultivaluedMap<String, String> petDetails = new MultivaluedHashMap<String, String>();
		petDetails.add(json, null);
		WsPdna wspdna = new WsPdna();
		Response result = wspdna.attachUserToOrgUnit(sessionId, "020404010103", petDetails, null);
		System.out.print(result.getEntity().toString());
	}

	@Test
	public void detachOrgUnit() throws Exception {
		String sessionId = getUserSessionIdForTestPurpose();
		JsonParser parser = new JsonParser();
		Object objects = parser.parse(new FileReader("C:\\Users\\Mihai\\OneDrive\\Desktop\\JsonSource.txt"));
		JsonObject jsonObject = (JsonObject) objects;
		String json = jsonObject.toString();
		MultivaluedMap<String, String> petDetails = new MultivaluedHashMap<String, String>();
		petDetails.add(json, null);
		WsPdna wspdna = new WsPdna();
		Response result = wspdna.detachUserToOrgUnit(sessionId, "0204040103", petDetails, null);
		System.out.print(result.getEntity().toString());
	}

	@Test
	public void testGetDependentLocationsOrgUnits() {
		String sessionId = getUserSessionIdForTestPurpose();
		// String sessionId =
		// getUserSessionIdForTestPurposeRegistrator(VC.T_REGISTRATOR, "pdna2024");
		WsPdna wspdna = new WsPdna();
		Response result = wspdna.getDependentDropdownOrgUnits(sessionId, "0204040103");
		System.out.print(result.getEntity().toString());
	}

	@Test
	public void testGetConfigModuleCardsPerUserGroup() {
		String sessionId = getUserSessionIdForTestPurposeRegistrator(VC.T_DISASTER_CASE_REG, "pdna2024");
		WsPdna wsp = new WsPdna();
		Response result = wsp.getConfigModuleCardsPerUserGroup(sessionId);
		System.out.print(result.getEntity().toString());
	}

	@Test
	public void testGetFormulas() {
		String sessionId = getUserSessionIdForTestPurpose();
		WsPdna wspdna = new WsPdna();
		Response result = wspdna.getFormulasForDisasterClaim(sessionId, 52321L, null);
		System.out.print(result.getEntity().toString());
	}

	@Test
	public void changeDisasterClaimStatus() {
		String sessionId = getUserSessionIdForTestPurpose();
		WsPdna wspdna = new WsPdna();
		MultivaluedMap<String, String> formVals = new MultivaluedHashMap<String, String>();
		formVals.add("objectId", "48991,48993");
		Response result = wspdna.changeDisasterClaimStatus(sessionId, formVals, null);
		System.out.print(result.getEntity().toString());
	}

	@Test
	public void generateReportsWithMultipleCriteria() {
		String sessionId = getUserSessionIdForTestPurpose();
		WsPdna wspdna = new WsPdna();
		Properties rb = new Properties();
		HelperMethods help = new HelperMethods();
		MultivaluedMap<String, String> formVals = new MultivaluedHashMap<String, String>();
		formVals.add(VC.YEAR, "2024");
		formVals.add(VC.DISASTER_OBJ_ID, "51673");
		formVals.add(VC.LOCATION_OBJ_ID, "0");
		formVals.add(VC.REPORT_NAME, "sendai_main");
		formVals.add(VC.LOCALE_CODE, "en_US");
		formVals.add(VC.OUTPUT_TYPE, "PDF");
		String reportName = formVals.get(VC.REPORT_NAME).get(0).toString();
		String outputType = formVals.get(VC.OUTPUT_TYPE).get(0).toString().toLowerCase();
		rb.put(VC.output_type, outputType);
		help.fillProperiesPerReportName(rb, reportName, formVals);
	}

	@Test
	public void testGetLocationLevels() {
		String sessionId = getUserSessionIdForTestPurpose();
		WsPdna wspdna = new WsPdna();
		Response resp = wspdna.getLocationLevels(sessionId, 26359L, null);
		System.out.println(resp.getEntity().toString());
	}

	@Test
	public void testGetLocationFullName() throws SvException {
		String sessionId = getUserSessionIdForTestPurpose();
		DbReader dbr = new DbReader();
		SvReader SVR = new SvReader(sessionId);
		String test = dbr.findLocationFullNameWithLocale(28071L, "en_US", SVR);
		System.out.println(test);
	}

	@Test
	public void testGetTranslatedLocations() {
		String sessionId = getUserSessionIdForTestPurpose();
		WsPdna wspdna = new WsPdna();
		Response resp = wspdna.getTranslatedLocations(sessionId, "0202070502", null);
		System.out.println(resp.getEntity().toString());
	}

	@Test
	public void testSetExternalIdToLocationsInDb() throws IOException {
		String path = "configuration\\locations-external_Id-kyrg.csv";
		try (SvReader svr = new SvReader(getUserSessionIdForTestPurpose()); SvWriter svw = new SvWriter(svr)) {
			LocationInstaller locInst = new LocationInstaller();
			locInst.setExternalIdToLocationsFromCSV(path, svr, svw, true);
			log4j.info("success");
		} catch (SvException e) {
			log4j.error(e);
		}
	}

	@Test
	public void testGetDisasterWithMultipleFilters() {
		String sessionId = getUserSessionIdForTestPurpose();
		assertNotEquals(sessionId, VC.EMPTY_STRING);
		WsPdna wsp = new WsPdna();
		MultivaluedMap<String, String> formVals = new MultivaluedHashMap<String, String>();
		formVals.add("NAME", "geodisaster");
		formVals.add("TABLE_NAME", "DISASTER");
		Response resp = wsp.getDisasterClaimsWithMultipleFiltersOrgUnit(sessionId, formVals, null);
		System.out.println(resp.getEntity().toString());
	}

	@Test
	public void testCalculateDlCumulative() {
		String sessionId = getUserSessionIdForTestPurpose();
		WsPdna wsp = new WsPdna();
		Response resp = wsp.calculateDLCummulative(sessionId, 56618L, null);
		System.out.println(resp.getEntity().toString());
	}

	@Test
	public void testGetDlCummulative() {
		String sessionId = getUserSessionIdForTestPurpose();
		WsPdna wsp = new WsPdna();
		Response resp = wsp.getDLCalculations(sessionId, 56618L, null);
		System.out.println(resp.getEntity().toString());
	}

	@Test
	public void testCreateSysParamIfNotExist() throws SvException {
		try (SvReader svr = new SvReader(getUserSessionIdForTestPurpose());
				SvWriter svw = new SvWriter(svr);
				SvSecurity svc = new SvSecurity(svw);
				SvParameter svp = new SvParameter(svw);
				SvLink svl = new SvLink(svr);) {
			DbReader dbr = new DbReader();
			dbr.createSysParamIfNotExist("PERSON_ID_LENGTH", "14", "java.lang.String", true, svw, svr);
		}
	}

	@Test
	public void testRegisterEntity() throws SvException, IOException {
		String sessionId = getUserSessionIdForTestPurpose();
		WsPdna wsp = new WsPdna();
		MultivaluedMap<String, String> formVals = new MultivaluedHashMap<String, String>();
		String path = "C:\\Users\\Tibro\\Desktop\\jsonSource.txt";
		fillMultivaluedMapFromFile(path, formVals);
		Response resp = wsp.registerEntity(sessionId, 57551L, "physical", formVals, null);
		System.out.println(resp.getEntity().toString());
	}

	@Test
	public void testgetAssetTypeSubsector() {
		String sessionId = getUserSessionIdForTestPurpose();
		AssetTypeInstaller installer = new AssetTypeInstaller();
		SvReader svr = null;
		try {
			svr = new SvReader(sessionId);
			String locale = "en_US";
			DbDataArray result = installer.getCodeListItemsWithLabelInfo(VC.SUBSECTOR_CODELIST, locale, svr);

			if (result == null || result.size() == 0) {
				System.out.println("No subsector found");
			} else {
				System.out.println("Rows returned from query:");
				for (DbDataObject dbo : result.getItems()) {
					System.out.println(dbo.toSimpleJson());
					System.out.println("Total subsectors fetched: " + result.getItems().size());
				}
			}
		} catch (SvException e) {
			e.printStackTrace();
			log4j.error("An error occurred while fetching subsectors: ", e.getMessage());
		} finally {
			if (svr != null) {
				svr.release();
			}
		}
	}

	@Test
	public void testInstallDefaultAssetTypesAccordingCodesConfiguration() {
		AssetTypeInstaller installer = new AssetTypeInstaller();
		try (SvReader svr = new SvReader(getUserSessionIdForTestPurpose()); SvWriter svw = new SvWriter(svr)) {
			String locale = "en_US";
			installer.installDefaultAssetTypesAccordingCodesConfiguration(locale, svr, svw, true);
			log4j.info("success");
		} catch (SvException e) {
			e.printStackTrace();
			Assert.fail("Exception occurred: " + e.getMessage());
		}
	}

	@Test
	public void testGetDataFilteredByOrgUnit() {
		String sessionId = getUserSessionIdForTestPurpose();
		WsPdna wspdna = new WsPdna();
		Response resp = wspdna.getDataFilteredByOrgUnits(sessionId, VC.FILTER_LOCATIONS, "0204", null);
		System.out.println(resp.getEntity().toString());
	}
}