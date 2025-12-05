package configuration.installer;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

import org.apache.logging.log4j.Logger;

import com.prtech.pdna.DbReader;
import com.prtech.pdna.VC;
import com.prtech.svarog.SvConf;
import com.prtech.svarog.SvException;
import com.prtech.svarog.SvReader;
import com.prtech.svarog.SvSecurity;
import com.prtech.svarog.SvUtil;
import com.prtech.svarog.SvWriter;
import com.prtech.svarog.svCONST;
import com.prtech.svarog_common.DbDataArray;
import com.prtech.svarog_common.DbDataObject;
import com.prtech.svarog_common.DbSearchCriterion;
import com.prtech.svarog_common.DbSearchExpression;
import com.prtech.svarog_common.DbSearchCriterion.DbCompareOperand;

public class LocationInstaller {
	static SvSecurity svSec;
	static String[] errMsg = new String[1];
	static final Logger log4j = SvConf.getLogger(LocationInstaller.class);

	@SuppressWarnings("deprecation")
	public static void main(String[] args) throws SvException {
		if (args.length != 4) {
			System.out.println("SvarogImport is missing mandatory command line parameters");
			System.exit(-2);
		}
		svSec = new SvSecurity();
		String token = svSec.logon(args[0].toUpperCase(), SvUtil.getMD5(args[1]));
		if (token == null || errMsg[0] != null) {
			System.out.println("Logon successful. Username and Password are valid.");
			System.exit(-2);
		}
		String action = args[2];
		switch (action) {
		case VC.LEVEL_1:
			installLocation(token, VC.STATE);
			break;
		case VC.LEVEL_2:
			installLocation(token, VC.REGION);
			break;
		case VC.LEVEL_3:
			installLocation(token, VC.MUNICIPALITY);
			break;
		case VC.LEVEL_4:
			installLocation(token, VC.COMMUNITY);
			break;
		case VC.LEVEL_5:
			installLocation(token, VC.VILLAGE);
			break;
		case VC.LEVEL_6:
			installLocation(token, VC.NEIGHBORHOOD);
			break;
		default:
			System.out.println("SvarogImport is missing mandatory command line parameters");
			break;
		}
	}

	public Integer countLevel(String[] row) {
		int count = 0;
		for (String unit : row) {
			if ("N/A".equals(unit)) {
				count++;
			}
		}
		return count;
	}

	/**
	 * Method for importing Locations in db
	 * 
	 * @param path         - the absolute path of the source file
	 * @param svr          - Svarog SvReader instance
	 * @param svw          - Svarog SvWriter instance
	 * @param shouldCommit - boolean variable that indicates if the changes should
	 *                     be committed
	 */
	public void importLocationsFromCSV(String path, SvReader svr, SvWriter svw, Boolean shouldCommit)
			throws IOException, SvException {
		BufferedReader reader = null;
		try {
			reader = new BufferedReader(new FileReader(path));
			DbDataArray finalDbDataArray = new DbDataArray();
			String line = "";
			String[] row;
			int recordsCount = 0;
			String level;
			String state;
			String region;
			String munic;
			String commun;
			String village;
			while ((line = reader.readLine()) != null) {
				recordsCount++;
				row = line.split(",");
				state = row[0];
				region = row[1];
				munic = row[2];
				commun = row[3];
				village = row[4];
				String levelNum = countLevel(row).toString();
				switch (levelNum) {
				case "4":
					level = "1";
					region = "";
					munic = "";
					commun = "";
					village = "";
					break;
				case "3":
					level = "2";
					munic = "";
					commun = "";
					village = "";
					break;
				case "2":
					level = "3";
					commun = "";
					village = "";
					break;
				case "1":
					level = "4";
					village = "";
					break;
				default:
					level = "5";
					break;
				}
				finalDbDataArray
						.addDataItem(createLocationIfNotExist(level, state, region, munic, commun, village, svr, svw));
				if (recordsCount == 100) {
					svw.saveObject(finalDbDataArray, shouldCommit);
					recordsCount = 0;
					finalDbDataArray = new DbDataArray();
				}
			}
			if (!finalDbDataArray.isEmpty()) {
				svw.saveObject(finalDbDataArray, shouldCommit);
			}
		} finally {
			if (reader != null) {
				reader.close();
			}
		}
	}

	/**
	 * Method for setting parent_id to Locations in db
	 * 
	 * @param svr          - Svarog SvReader instance
	 * @param svw          - Svarog SvWriter instance
	 * @param shouldCommit - boolean variable that indicates if the changes should
	 *                     be committed
	 */
	public void setParentIdToLocationsInDb(SvReader svr, SvWriter svw, Boolean shouldCommit) {
		DbDataArray finalDbDataArray = new DbDataArray();
		DbReader dbr = new DbReader();
		String level = VC.EMPTY_STRING;
		String locLevel = VC.EMPTY_STRING;
		int commitCount = 100;
		try {
			DbDataArray dboLocations = svr.getObjectsByTypeId(SvReader.getTypeIdByName(VC.LOCATION), null, null, null);
			DbDataObject dboHeadQuarter = dbr.searchDbObjectBySingleFilter(svCONST.OBJECT_TYPE_ORG_UNITS, VC.NAME,
					VC.HEADQUARTER, svr);
			for (DbDataObject location : dboLocations.getItems()) {
				level = location.getAsString(VC.LEVEL);
				locLevel = location.getAsString(VC.LEVEL + "_" + level);
				DbDataObject dboOrgUnit = dbr.searchDbObjectBySingleFilter(svCONST.OBJECT_TYPE_ORG_UNITS, VC.NAME,
						locLevel, svr);
				if (level.equals("1")) {
					location.setParentId(dboHeadQuarter.getObjectId());
				} else {
					location.setParentId(dboOrgUnit.getObjectId());
				}
				finalDbDataArray.addDataItem(location);
				if (finalDbDataArray.size() == commitCount) {
					svw.saveObject(finalDbDataArray, true);
					finalDbDataArray = new DbDataArray();
				}
			}
			if (finalDbDataArray.size() > 0) {
				svw.saveObject(finalDbDataArray, true);
			}
		} catch (SvException e) {
			log4j.error(e.getFormattedMessage(), e);
		}
	}

	/**
	 * Method for setting External_id to Location in db
	 * 
	 * @param path         - the absolute path of the source file
	 * @param svr          - Svarog SvReader instance
	 * @param svw          - Svarog SvWriter instance
	 * @param shouldCommit - boolean variable that indicates if the changes should
	 *                     be committed
	 */
	public void setExternalIdToLocationsFromCSV(String path, SvReader svr, SvWriter svw, Boolean shouldCommit)
			throws IOException, SvException {
		BufferedReader reader = null;
		try {
			reader = new BufferedReader(new FileReader(path));
			DbDataArray finalDbDataArray = new DbDataArray();
			String line = "";
			String[] row;
			int commitCount = 100;
			String location_code;
			String external_id;
			while ((line = reader.readLine()) != null) {
				row = line.split(",");
				location_code = row[0];
				external_id = row[1];
				int levelNum = location_code.length() / 2;
				String level = String.valueOf(levelNum);
				DbDataObject dboLocation = findLocationInInDb(level, location_code, svr);
				if (dboLocation != null) {
					dboLocation.setVal(VC.EXTERNAL_ID, Long.valueOf(external_id));
					finalDbDataArray.addDataItem(dboLocation);
				}
				if (finalDbDataArray.size() == commitCount) {
					svw.saveObject(finalDbDataArray, true);
					finalDbDataArray = new DbDataArray();
				}
			}
			if (finalDbDataArray.size() > 0) {
				svw.saveObject(finalDbDataArray, true);
			}
		} finally {
			if (reader != null) {
				reader.close();
			}
		}
	}

	/**
	 * Method for checking if location already exists
	 * 
	 * @param level         - Level of the location
	 * @param location_code - Location code value
	 * @param svr           - SvReader instance
	 * @return DbDataObject
	 */
	public DbDataObject findLocationInInDb(String level, String location_code, SvReader svr) throws SvException {
		DbDataArray location = null;
		DbDataObject result = new DbDataObject();
		DbSearchExpression dbse = new DbSearchExpression();
		DbSearchCriterion dbCrit1 = new DbSearchCriterion(VC.LEVEL, DbSearchCriterion.DbCompareOperand.EQUAL, level);
		DbSearchCriterion dbCrit2 = new DbSearchCriterion(VC.LEVEL + "_" + level,
				DbSearchCriterion.DbCompareOperand.EQUAL, location_code);
		dbse.addDbSearchItem(dbCrit1).addDbSearchItem(dbCrit2);
		location = svr.getObjects(dbse, SvReader.getTypeIdByName(VC.LOCATION), null, 0, 0);
		if (!location.isEmpty()) {
			result = location.getItems().get(0);
		}
		return result;
	}

	/**
	 * Method that creates LOCATION if it does not exist
	 * 
	 * @param level
	 * @param state
	 * @param region
	 * @param munic
	 * @param commun
	 * @param village
	 * @param svr
	 * @param svw
	 * @throws SvException
	 */
	public DbDataObject createLocationIfNotExist(String level, String state, String region, String munic, String commun,
			String village, SvReader svr, SvWriter svw) throws SvException {
		DbDataObject dboLocation = checkIfLocationExistsInDb(level, state, region, munic, commun, village, svr);
		if (dboLocation.getObjectId() == 0L) {
			dboLocation = new DbDataObject();
			dboLocation.setObjectType(SvReader.getTypeIdByName(VC.LOCATION));
			dboLocation.setVal(VC.LEVEL, level);
			dboLocation.setVal(VC.LEVEL_1, state);
			dboLocation.setVal(VC.LEVEL_2, region);
			dboLocation.setVal(VC.LEVEL_3, munic);
			dboLocation.setVal(VC.LEVEL_4, commun);
			dboLocation.setVal(VC.LEVEL_5, village);
			log4j.info("Location " + village + " is imported successfully.");
		} else {
			log4j.info("Location " + village + " already exists.");
		}
		return dboLocation;
	}

	/**
	 * Method for checking if location already exists
	 * 
	 * @param level   - Level of the location
	 * @param state   - Level of the location
	 * @param region  - Level of the location
	 * @param munic   - Level of the location
	 * @param commun  - Level of the location
	 * @param village - Level of the location
	 * @param svr     - SvReader instance
	 * @return DbDataObject
	 */
	public DbDataObject checkIfLocationExistsInDb(String level, String state, String region, String munic,
			String commun, String village, SvReader svr) throws SvException {
		DbDataArray location = null;
		DbDataObject result = new DbDataObject();
		DbSearchExpression dbse = new DbSearchExpression();
		DbSearchCriterion dbCrit1 = new DbSearchCriterion(VC.LEVEL, DbSearchCriterion.DbCompareOperand.EQUAL, level);
		DbSearchCriterion dbCrit2 = new DbSearchCriterion(VC.LEVEL_1, DbSearchCriterion.DbCompareOperand.EQUAL, state);
		DbSearchCriterion dbCrit3 = new DbSearchCriterion(VC.LEVEL_2, DbSearchCriterion.DbCompareOperand.EQUAL, region);
		DbSearchCriterion dbCrit4 = new DbSearchCriterion(VC.LEVEL_3, DbSearchCriterion.DbCompareOperand.EQUAL, munic);
		DbSearchCriterion dbCrit5 = new DbSearchCriterion(VC.LEVEL_4, DbSearchCriterion.DbCompareOperand.EQUAL, commun);
		DbSearchCriterion dbCrit6 = new DbSearchCriterion(VC.LEVEL_5, DbSearchCriterion.DbCompareOperand.EQUAL,
				village);
		dbse.addDbSearchItem(dbCrit1).addDbSearchItem(dbCrit2).addDbSearchItem(dbCrit3).addDbSearchItem(dbCrit4)
				.addDbSearchItem(dbCrit5).addDbSearchItem(dbCrit6);
		location = svr.getObjects(dbse, SvReader.getTypeIdByName(VC.LOCATION), null, 0, 0);
		if (!location.isEmpty()) {
			result = location.getItems().get(0);
		}
		return result;
	}

	public static long installLocation(String token, String codelistName) {
		String field1 = "", field2 = "", field3 = "", field4 = "", field5 = "", field6 = "", code = "";
		SvReader svr = null;
		SvWriter svw = null;
		try {
			svr = new SvReader(token);
			svr.setAutoCommit(false);
			svw = new SvWriter(svr);
			DbReader dbr = new DbReader();
			DbDataArray existingAreas = dbr.searchDbObjectsBySingleFilter(svCONST.OBJECT_TYPE_CODE,
					VC.PARENT_CODE_VALUE, codelistName, svr);
			DbDataArray objectsToSave = new DbDataArray();
			Long objectTypeId = SvReader.getTypeIdByName(VC.LOCATION);
			DbDataObject dbo = null;
			if (existingAreas.size() > 0) {
				for (DbDataObject obj : existingAreas.getItems()) {
					code = obj.getVal(VC.CODE_VALUE).toString();
					dbo = new DbDataObject();
					dbo.setObjectType(objectTypeId);
					switch (codelistName) {
					case VC.STATE:
						field1 = code.substring(0, 2);
						dbo.setVal(VC.LEVEL_1, field1);
						dbo.setVal(VC.LEVEL, "1");
						break;
					case VC.REGION:
						field1 = code.substring(0, 2);
						field2 = code.substring(0, 4);
						dbo.setVal(VC.LEVEL_1, field1);
						dbo.setVal(VC.LEVEL_2, field2);
						dbo.setVal(VC.LEVEL, "2");
						break;
					case VC.MUNICIPALITY:
						field1 = code.substring(0, 2);
						field2 = code.substring(0, 4);
						field3 = code.substring(0, 6);
						dbo.setVal(VC.LEVEL_1, field1);
						dbo.setVal(VC.LEVEL_2, field2);
						dbo.setVal(VC.LEVEL_3, field3);
						dbo.setVal(VC.LEVEL, "3");
						break;
					case VC.COMMUNITY:
						field1 = code.substring(0, 2);
						field2 = code.substring(0, 4);
						field3 = code.substring(0, 6);
						field4 = code.substring(0, 8);
						dbo.setVal(VC.LEVEL_1, field1);
						dbo.setVal(VC.LEVEL_2, field2);
						dbo.setVal(VC.LEVEL_3, field3);
						dbo.setVal(VC.LEVEL_4, field4);
						dbo.setVal(VC.LEVEL, "4");
						break;
					case VC.VILLAGE:
						field1 = code.substring(0, 2);
						field2 = code.substring(0, 4);
						field3 = code.substring(0, 6);
						field4 = code.substring(0, 8);
						field5 = code.substring(0, 10);
						dbo.setVal(VC.LEVEL_1, field1);
						dbo.setVal(VC.LEVEL_2, field2);
						dbo.setVal(VC.LEVEL_3, field3);
						dbo.setVal(VC.LEVEL_4, field4);
						dbo.setVal(VC.LEVEL_5, field5);
						dbo.setVal(VC.LEVEL, "5");
						break;
					case VC.NEIGHBORHOOD:
						field1 = code.substring(0, 2);
						field2 = code.substring(0, 4);
						field3 = code.substring(0, 6);
						field4 = code.substring(0, 8);
						field5 = code.substring(0, 10);
						field6 = code.substring(0, 12);
						dbo.setVal(VC.LEVEL_1, field1);
						dbo.setVal(VC.LEVEL_2, field2);
						dbo.setVal(VC.LEVEL_3, field3);
						dbo.setVal(VC.LEVEL_4, field4);
						dbo.setVal(VC.LEVEL_5, field5);
						dbo.setVal(VC.LEVEL_6, field6);
						dbo.setVal(VC.LEVEL, "6");
						break;
					default:
						break;
					}
					objectsToSave.addDataItem(dbo);
					if (objectsToSave.size() == 100) {
						svw.saveObject(objectsToSave, true);
						objectsToSave = new DbDataArray();
					}
				}
				if (!objectsToSave.isEmpty()) {
					svw.saveObject(objectsToSave, true);
				}
			}
		} catch (Exception e1) {
			e1.printStackTrace();
		}
		return 0L;
	}
}