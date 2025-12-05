package com.prtech.pdna;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;

import javax.ws.rs.core.MultivaluedMap;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.joda.time.DateTime;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.prtech.svarog.I18n;
import com.prtech.svarog.SvConf;
import com.prtech.svarog.SvCore;
import com.prtech.svarog.SvException;
import com.prtech.svarog.SvReader;
import com.prtech.svarog.SvSecurity;
import com.prtech.svarog.SvWriter;
import com.prtech.svarog.svCONST;
import com.prtech.svarog_common.DbDataArray;
import com.prtech.svarog_common.DbDataObject;
import com.prtech.svarog_common.DbQueryExpression;
import com.prtech.svarog_common.DbQueryObject;
import com.prtech.svarog_common.DbQueryObject.DbJoinType;
import com.prtech.svarog_common.DbQueryObject.LinkType;
import com.prtech.svarog_common.DbSearch.DbLogicOperand;
import com.prtech.svarog_common.DbSearchCriterion;
import com.prtech.svarog_common.DbSearchCriterion.DbCompareOperand;
import com.prtech.svarog_common.DbSearchExpression;

public class DbReader {

	static final Logger log4j = LogManager.getLogger(DbReader.class.getName());

	public static boolean checkUniqueData(String tableName, String fieldName, Object data, SvReader svr)
			throws SvException {
		boolean isUnique = true;
		Long typeId = SvReader.getTypeIdByName(tableName);
		try {
			DbSearchCriterion dbc1 = new DbSearchCriterion(fieldName, DbCompareOperand.EQUAL, data);
			DbSearchExpression dbe = new DbSearchExpression().addDbSearchItem(dbc1);
			DbDataArray dba = svr.getObjects(dbe, typeId, null, 0, 0);
			if (dba.getItems().size() > 0) {
				isUnique = false;
			}
		} catch (SvException e) {
			e.printStackTrace();
			isUnique = false;
		}
		return isUnique;
	}

	/**
	 * Method that gets the locale for the logged in user
	 * 
	 * @param svr
	 * @return
	 */
	public String getLocaleId(SvReader svr) {
		String locale = SvConf.getDefaultLocale();
		try {
			if (svr.getUserLocale(SvReader.getUserBySession(svr.getSessionId())) != null) {
				DbDataObject localeObj = svr.getUserLocale(SvReader.getUserBySession(svr.getSessionId()));
				if (localeObj.getVal("LOCALE_ID").toString() != null)
					locale = localeObj.getVal("LOCALE_ID").toString();
			}
		} catch (SvException e) {
			log4j.error(e.getFormattedMessage(), e);
		}
		return locale;
	}

	public boolean checkIfFieldExists(String tableName, String fieldName, SvReader svr) throws SvException {
		boolean fieldExists = false;
		DbDataArray dboFieldsPerTable = SvCore.getFields(SvCore.getTypeIdByName(tableName));
		for (DbDataObject field : dboFieldsPerTable.getItems()) {
			if (field.getVal(VC.FIELD_NAME).toString().equals(fieldName)) {
				fieldExists = true;
				break;
			}
		}
		return fieldExists;
	}

	public static boolean isFutureDate(Date firstDate) {
		boolean result = true;
		long millis = System.currentTimeMillis();
		java.sql.Date date = new java.sql.Date(millis);
		if (firstDate.compareTo(date) > 0) {
			result = true;
		} else {
			result = false;
		}
		return result;
	}

	public static boolean isPastDate(Date firstDate) {
		boolean result = true;
		long millis = System.currentTimeMillis();
		java.sql.Date date = new java.sql.Date(millis);
		if (firstDate.compareTo(date) < 0) {
			result = true;
		} else {
			result = false;
		}
		return result;
	}

	/**
	 * This method is a general method, for searching and getting back the object
	 * from the database, with or without using cache
	 * 
	 * @param objectId  - objectId of the object we are looking for
	 * @param tableName - name of the table in order to fetch the appropriate object
	 *                  type
	 * @param useCache  - flag if we want to use use the cache or not
	 * @param svr       - SvReader instance
	 * @return DbDaataObject
	 * @throws SvException
	 */
	public static DbDataObject getObjectVersion(Long objectId, String tableName, Boolean useCache, SvReader svr)
			throws SvException {
		DbDataObject obj = null;
		if (useCache) {
			obj = svr.getObjectById(objectId, SvReader.getTypeIdByName(tableName), null);
		} else {
			obj = svr.getObjectById(objectId, SvReader.getTypeIdByName(tableName), new DateTime());
		}
		return obj;
	}

	/**
	 * Method for searching objects in table (with given objectTypeId) which
	 * contains given value in given column
	 * 
	 * @param objType
	 * @param columnToSearch
	 * @param valueToSearch
	 * @return DbDataArray
	 */
	public DbDataArray searchForObjects(long objType, String columnToSearch, String valueToSearch, SvReader svReader)
			throws SvException {
		DbDataArray dba = null;
		DbSearchExpression expr = new DbSearchExpression();
		expr.addDbSearchItem(new DbSearchCriterion(columnToSearch, DbCompareOperand.EQUAL, valueToSearch));
		dba = svReader.getObjects(expr, objType, null, 0, 0);
		return dba;
	}

	/**
	 * Get fields by table name
	 * 
	 * @param table_name
	 * @param category
	 * @param type
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public DbDataArray findFieldList(String table_name, String category, String type, SvReader svr) throws SvException {
		DbDataObject tableObject = SvCore.getDbtByName(table_name);
		DbDataArray typetoGet = svr.getObjectsByParentId(tableObject.getObjectId(), svCONST.OBJECT_TYPE_FIELD, null, 0,
				0, VC.SORT_ORDER);
		ArrayList<String> ignoreFields = getIgnoredFields(table_name, category, type);
		if (!ignoreFields.isEmpty()) {
			typetoGet = removeFieldsFromArray(typetoGet, ignoreFields, svr);
		}
		return typetoGet;
	}

	/**
	 * Remove custom fields from an array
	 * 
	 * @param table_name
	 * @param category
	 * @param type
	 * @return
	 */
	private ArrayList<String> getIgnoredFields(String table_name, String category, String type) {
		ArrayList<String> ignoreFields = new ArrayList<>();

		switch (table_name) {
		case VC.ENTITY:
			switch (category) {
			case VC.physical:
				break;
			case VC.legal:
				ignoreFields.add(VC.ADDITIONAL_NAME);
				ignoreFields.add(VC.SURNAME);
				ignoreFields.add(VC.GENDER);
				break;
			default:
				break;
			}
			break;
		case VC.ASSET_TYPE:
			switch (category) {
			case VC.codeValue_1: // crops
				ignoreFields.add(VC.CATCH_PER_DAY);
				// ignoreFields.add(VC.STANDARD_RECOVERY);
				// ignoreFields.add(VC.REPLANTING_COST);
				ignoreFields.add(VC.REPLACEMENT_COST_UNIT);
				ignoreFields.add(VC.TIME_UNIT);
				ignoreFields.add(VC.SENDAI_CATEGORY);
				break;
			case VC.codeValue_2: // livestock
			case VC.codeValue_3: // aquaculture
				ignoreFields.add(VC.CATCH_PER_DAY);
				ignoreFields.add(VC.EXPECTED_YIELD);
				ignoreFields.add(VC.ESTIMATED_PRICE);
				ignoreFields.add(VC.TIME_UNIT);
				ignoreFields.add(VC.SENDAI_CATEGORY);
				// ignoreFields.add(VC.STANDARD_RECOVERY);
				// ignoreFields.add(VC.REPLANTING_COST);
				// ignoreFields.add(VC.STD_INCOME_PER_UNIT);
				break;
			case VC.codeValue_41: // fishery
			case VC.codeValue_4:
				ignoreFields.add(VC.STANDARD_RECOVERY);
				ignoreFields.add(VC.EXPECTED_YIELD);
				ignoreFields.add(VC.ESTIMATED_PRICE);
				// ignoreFields.add(VC.REPLANTING_COST);
				// ignoreFields.add(VC.CATCH_PER_DAY);
				ignoreFields.add(VC.REPLACEMENT_COST_UNIT);
				ignoreFields.add(VC.SENDAI_CATEGORY);
				break;
			case VC.codeValue_5: // forestry
				ignoreFields.add(VC.CATCH_PER_DAY);
				ignoreFields.add(VC.EXPECTED_YIELD);
				ignoreFields.add(VC.TIME_UNIT);
				ignoreFields.add(VC.ESTIMATED_PRICE);
				ignoreFields.add(VC.STANDARD_RECOVERY);
				// ignoreFields.add(VC.REPLANTING_COST);
				ignoreFields.add(VC.STD_INCOME_PER_UNIT);
				ignoreFields.add(VC.REPLACEMENT_COST_UNIT);
				ignoreFields.add(VC.SENDAI_CATEGORY);
				break;
			case VC.codeValue_6: // items
				ignoreFields.add(VC.CATCH_PER_DAY);
				ignoreFields.add(VC.EXPECTED_YIELD);
				ignoreFields.add(VC.STD_INCOME_PER_UNIT);
				ignoreFields.add(VC.ESTIMATED_PRICE);
				ignoreFields.add(VC.TIME_UNIT);
			default:
				ignoreFields.add(VC.CATCH_PER_DAY);
				break;
			}
			break;
		case VC.DISASTER_CLAIM:
			ignoreFields.add(VC.TARGET);
			ignoreFields.add(VC.DISASTER_CLAIM_ID);
			break;
		case VC.CLD_BASIC:
			switch (category) {
			case VC.codeValue_21:
				ignoreFields.add(VC.AVG_WEIGHT_DEAD);
				break;
			case VC.codeValue_31:
				switch (type) {
				case VC.codeValue_311:
				case VC.codeValue_312:
					ignoreFields.add(VC.RETURN_REVENUE);
					ignoreFields.add(VC.COMMODITY_OR_ASSET);
					break;
				case VC.codeValue_313:
				case VC.codeValue_314:
					ignoreFields.add(VC.YIELD_REDUCTION);
					ignoreFields.add(VC.RETURN_REVENUE);
					ignoreFields.add(VC.STD_ANNUAL_INCOME);
					ignoreFields.add(VC.RECOVERY_COST);
					break;
				default:
					break;
				}
				break;
			case VC.codeValue_41:
				ignoreFields.add(VC.RETURN_REVENUE);
				ignoreFields.add(VC.REPLACEMENT_COST);
				ignoreFields.add(VC.RECOVERY_COST);
				ignoreFields.add(VC.C_DAMAGED_UNITS);
				ignoreFields.add(VC.C_DESTROYED_UNITS);
				break;
			case VC.codeValue_51:
				ignoreFields.add(VC.REPLACEMENT_COST);
				ignoreFields.add(VC.STD_ANNUAL_INCOME);
				ignoreFields.add(VC.RECOVERY_COST);
				break;
			case VC.codeValue_13:
			case VC.codeValue_22:
			case VC.codeValue_32:
			case VC.codeValue_42:
			case VC.codeValue_52:
			case VC.codeValue_61:
			case VC.codeValue_62:
			case VC.codeValue_63:
			case VC.codeValue_64:
				ignoreFields.add(VC.YIELD_REDUCTION);
				ignoreFields.add(VC.RETURN_REVENUE);
				ignoreFields.add(VC.RECOVERY_COST);
				ignoreFields.add(VC.STD_ANNUAL_INCOME);
				break;
			case "0":
				ignoreFields.add(VC.YIELD_REDUCTION);
				ignoreFields.add(VC.RETURN_REVENUE);
				ignoreFields.add(VC.RECOVERY_COST);
				break;
			default:
				ignoreFields.add(VC.COMMODITY_OR_ASSET);
				ignoreFields.add(VC.NOTE);
				break;
			}
			break;
		case VC.ASSET_CLAIM:
			ignoreFields.add(VC.LOCATION_OBJ_ID);
			switch (category) {
			case "cld":
				ignoreFields.add(VC.ASSET_TYPE_ID);
				ignoreFields.add(VC.PROPERTY_NAME);
				// ignoreFields.add(VC.COMMODITY_OR_ASSET);
				ignoreFields.add(VC.CADASTRAL_MUNIC);
				ignoreFields.add(VC.CADASTRAL_DIVISION);
				ignoreFields.add(VC.CADASTRAL_PARCEL);
				ignoreFields.add(VC.UNIT);
				ignoreFields.add(VC.DAMAGED_UNITS);
				ignoreFields.add(VC.DESTROYED_UNITS);
				ignoreFields.add(VC.UNITS_BEFORE);
				// ignoreFields.add(VC.NOTE);
				ignoreFields.add(VC.CLD_OBJECT_ID);
				ignoreFields.add(VC.LOCATION);
				ignoreFields.add(VC.LONGITUDE);
				ignoreFields.add(VC.LATITUDE);
				ignoreFields.add(VC.C_DAMAGED_UNITS);
				ignoreFields.add(VC.C_DESTROYED_UNITS);
				if (category.startsWith(VC.codeValue_5) || category.startsWith(VC.codeValue_4)) {
					ignoreFields.add(VC.REPLACEMENT_COST);
					ignoreFields.add(VC.RECOVERY_COST);
					// ignoreFields.add(VC.TIMBER_VOLUME);
					// ignoreFields.add(VC.AGE_TIMBER_STANDS);
				}
				break;
			case VC.codeValue_5:
				if (!type.equals(VC.codeValue_52))
					ignoreFields.add(VC.DESTROYED_UNITS);
				break;
			case VC.codeValue_4:
				ignoreFields.add(VC.DESTROYED_UNITS);
				ignoreFields.add(VC.UNITS_BEFORE);
				break;
			}
			break;
		case VC.DISASTER:
			// ignoreFields.add(VC.LOCATION_OBJ_ID);
			if (!Objects.isNull(category)) {
				if (category.equals(VC.report)) {
					ignoreFields.add(VC.NAME);
					ignoreFields.add(VC.DESCRIPTION);
					ignoreFields.add(VC.LOCATION);
					ignoreFields.add(VC.DISASTER_TYPE_ID);
					ignoreFields.add(VC.YEAR);
				}
			}
			break;
		case VC.LOCATION:
			if (category.equals("ui")) {
				ignoreFields.add(VC.LEVEL);
				ignoreFields.add(VC.LEVEL_1);
				ignoreFields.add(VC.LEVEL_2);
				ignoreFields.add(VC.LEVEL_3);
				ignoreFields.add(VC.LEVEL_4);
				ignoreFields.add(VC.LEVEL_5);
				ignoreFields.add(VC.LEVEL_6);
			} else if (category.equals("edit")) {
				ignoreFields.add(VC.LEVEL);
			}
		case VC.CLD_FORESTRY:
			switch (type) {
			case VC.codeValue_511:
			case VC.codeValue_513:
				ignoreFields.add(VC.REPLANTING_INDEX);
				ignoreFields.add(VC.AFFECTED_AREA);
				ignoreFields.add(VC.REPLANTING_INDEX_COST);
				break;
			case VC.codeValue_512:
				ignoreFields.add(VC.YEARS_OF_REDUCTION);
				ignoreFields.add(VC.HARVEST_VALUE);
				ignoreFields.add(VC.AFFECTED_AREA);
				break;
			}
			break;
		case VC.DL_CUMULATIVE:
			ignoreFields.add(VC.PKID);
			break;
		default:
			break;
		}
		ignoreFields.add(VC.AVG_WEIGHT_DEAD);
		return ignoreFields;
	}

	/**
	 * Remove custom fields from an array
	 * 
	 * @param fields
	 * @param ignoreFields
	 * @param svr
	 * @return
	 */
	private DbDataArray removeFieldsFromArray(DbDataArray fields, ArrayList<String> ignoreFields, SvReader svr) {
		DbDataArray filteredFields = new DbDataArray();
		for (DbDataObject field : fields.getItems()) {
			String fieldName = field.getVal(VC.FIELD_NAME).toString();
			if (!ignoreFields.contains(fieldName)) {
				filteredFields.addDataItem(field);
			}
		}
		return filteredFields;
	}

	/**
	 * Method that checks if the Entity is linked to a Disaster_claim
	 * 
	 * @param dbo
	 * @param SvReader
	 * @return
	 * @throws SvException
	 */
	public Boolean checkIfEntityIsLinkedToDisasterClaim(DbDataObject dbo, SvReader svr) throws SvException {
		Boolean res = false;
		DbDataObject dbLinkType = SvCore.getLinkType(VC.ENTITY_DISASTER_CLAIM, SvReader.getTypeIdByName(VC.ENTITY),
				SvReader.getTypeIdByName(VC.DISASTER_CLAIM));
		DbDataArray entityLinkedWithDisasterClaim = svr.getObjectsByLinkedId(dbo.getObjectId(),
				SvReader.getTypeIdByName(VC.ENTITY), dbLinkType, SvReader.getTypeIdByName(VC.DISASTER_CLAIM), false,
				null, 0, 0);
		if (entityLinkedWithDisasterClaim != null && !entityLinkedWithDisasterClaim.isEmpty()) {
			res = true;
		}
		return res;
	}

	/**
	 * Method that checks if the Disaster is associated with Disaster claims
	 * 
	 * @param disaster_id
	 * @param SvReader
	 * @return
	 * @throws SvException
	 */
	public Boolean checkIfDisasterIsAssociatedWithDisasterClaim(Long disaster_id, SvReader svr) throws SvException {
		Boolean res = false;
		DbDataArray dboDisasterClaim = svr.getObjectsByParentId(disaster_id,
				SvReader.getTypeIdByName(VC.DISASTER_CLAIM), null);
		if (dboDisasterClaim != null && !dboDisasterClaim.isEmpty()) {
			res = true;
		}
		return res;
	}

	/**
	 * Find mandatory fields by table name
	 * 
	 * @param table_name
	 * @param type
	 * @param svr
	 * @return
	 */
	public ArrayList<String> findMoreMandatoryFields(String table_name, String type, SvReader svr) {
		ArrayList<String> mandatoryFields = new ArrayList<>();

		switch (table_name) {
		case VC.ENTITY:
			mandatoryFields.add(VC.LOCATION);
			switch (type) {
			case VC.physical:
				mandatoryFields.add(VC.SURNAME);
				break;
			default:
				break;
			}
			break;
		case VC.DISASTER_CLAIM:
			mandatoryFields.add(VC.LOCATION);
			mandatoryFields.add(VC.DISASTER_NAME);
			if (type.equals(VC.physical)) {
				mandatoryFields.add(VC.SURNAME);
			}
			break;
		case VC.ASSET_CLAIM:
			mandatoryFields.add(VC.LOCATION);
			mandatoryFields.add(VC.COMMODITY_OR_ASSET);
			mandatoryFields.add(VC.UNITS_BEFORE);
			break;
		case VC.DISASTER:
			mandatoryFields.add(VC.LOCATION);
			mandatoryFields.add(VC.TYPE_CODELIST);
			break;
		default:
			break;
		}

		return mandatoryFields;
	}

	public DbDataArray getDependentAssetType(String codeItemValue, SvReader svr) throws SvException {
		DbDataArray result = null;
		String codeListName = VC.EMPTY_STRING;
		if (codeItemValue != null && codeItemValue.trim().length() > 0) {
			if (codeItemValue.length() > 3) {
				log4j.error(VC.dala_error_invalidInputParam);
			}
			if (codeItemValue.length() == 1) {
				codeListName = VC.SUBSECTOR_CATEGORY;
			} else if (codeItemValue.length() == 2) {
				codeListName = VC.ASSET_TYPE_TYPE;
			} else if (codeItemValue.length() == 3) {
				codeListName = VC.ASSET_TYPE_ADDITIONAL;
			}
			result = searchForDependentDbDataObjects(codeItemValue, codeListName, svr);
		}
		return result;
	}

	protected DbDataArray getDependentDisasterType(String codeItemValue, SvReader svr) throws SvException {
		DbDataArray result = null;
		String codeListName = VC.EMPTY_STRING;
		if (codeItemValue != null && codeItemValue.trim().length() > 0) {
			if (codeItemValue.length() > 3) {
				log4j.error(VC.dala_error_invalidInputParam);
			}
			if (codeItemValue.length() == 1) {
				codeListName = VC.SPECIFIC_DISASTER;
			}
			result = searchForDependentDbDataObjects(codeItemValue, codeListName, svr);
		}
		return result;
	}

	/**
	 * Method that returns dependent area locations
	 * 
	 * @param codeItemValue
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	protected DbDataArray getDependentArea(String codeItemValue, SvReader svr) throws SvException {
		DbDataArray result = null;
		String codeListName = VC.EMPTY_STRING;
		if (codeItemValue != null && codeItemValue.trim().length() > 0) {
			if (!(codeItemValue.length() == 2 || codeItemValue.length() == 4 || codeItemValue.length() == 6
					|| codeItemValue.length() == 8 || codeItemValue.length() == 10)) {
				log4j.error(VC.dala_error_invalidInputParam);
			}
			switch (codeItemValue.length()) {
			case 2:
				codeListName = VC.REGION;
				break;
			case 4:
				codeListName = VC.MUNICIPALITY;
				break;
			case 6:
				codeListName = VC.COMMUNITY;
				break;
			case 8:
				codeListName = VC.VILLAGE;
				break;
			case 10:
				codeListName = VC.LOCATION_LEVEL_6;
				break;
			}
			result = searchForDependentDbDataObjects(codeItemValue, codeListName, svr);
		}
		return result;
	}

	public DbDataArray findDependentLocations(String codeItemValue, String parentLocationId, SvReader svr)
			throws SvException {
		String level = VC.EMPTY_STRING;
		String compareValue = VC.EMPTY_STRING;
		String nextLevelField = VC.EMPTY_STRING;
		String nextLevel = VC.EMPTY_STRING;
		String dependentParentValue = VC.EMPTY_STRING;
		DbDataArray foundData = null;
		DbDataObject parentLocation = svr.getObjectById(Long.parseLong(parentLocationId),
				SvReader.getTypeIdByName(VC.LOCATION), null);

		if (!Objects.isNull(parentLocation)) {
			int size = codeItemValue.length();
			level = parentLocation.getVal(VC.LEVEL).toString();
			switch (level) {
			case VC.codeValue_1:
				dependentParentValue = parentLocation.getVal(VC.LEVEL_1).toString();
				break;
			case VC.codeValue_2:
				dependentParentValue = parentLocation.getVal(VC.LEVEL_2).toString();
				break;
			case VC.codeValue_3:
				dependentParentValue = parentLocation.getVal(VC.LEVEL_3).toString();
				break;
			case VC.codeValue_4:
				dependentParentValue = parentLocation.getVal(VC.LEVEL_4).toString();
				break;
			case VC.codeValue_5:
				dependentParentValue = parentLocation.getVal(VC.LEVEL_5).toString();
				break;
			case VC.codeValue_6:
				dependentParentValue = parentLocation.getVal(VC.LEVEL_6).toString();
				break;
			default:
				break;
			}

			if (size == 1) {
				nextLevel = VC.codeValue_1;
				nextLevelField = VC.LEVEL_1;
				compareValue = dependentParentValue.substring(0, 2);
			} else if (size == 2) {
				nextLevel = VC.codeValue_2;
				nextLevelField = VC.LEVEL_2;
				if (level.equals(VC.codeValue_1)) {
					compareValue = dependentParentValue;
				} else {
					compareValue = dependentParentValue.substring(0, 4);
				}
			} else if (size == 4) {
				nextLevel = VC.codeValue_3;
				nextLevelField = VC.LEVEL_3;
				if (level.equals(VC.codeValue_1) || level.equals(VC.codeValue_2)) {
					compareValue = dependentParentValue;
				} else {
					compareValue = dependentParentValue.substring(0, 6);
				}
			} else if (size == 6) {
				nextLevel = VC.codeValue_4;
				nextLevelField = VC.LEVEL_4;
				if (level.equals(VC.codeValue_1) || level.equals(VC.codeValue_2) || level.equals(VC.codeValue_3)) {
					compareValue = dependentParentValue;
				} else {
					compareValue = dependentParentValue.substring(0, 8);
				}
			} else if (size == 8) {
				nextLevel = VC.codeValue_5;
				nextLevelField = VC.LEVEL_5;
				if (level.equals(VC.codeValue_1) || level.equals(VC.codeValue_2) || level.equals(VC.codeValue_3)
						|| level.equals(VC.codeValue_4)) {
					compareValue = dependentParentValue;
				} else {
					compareValue = dependentParentValue.substring(0, 10);
				}
			} else if (size == 10) {
				nextLevel = VC.codeValue_6;
				nextLevelField = VC.LEVEL_6;
				if (level.equals(VC.codeValue_1) || level.equals(VC.codeValue_2) || level.equals(VC.codeValue_3)
						|| level.equals(VC.codeValue_4) || level.equals(VC.codeValue_5)) {
					compareValue = dependentParentValue;
				} else {
					compareValue = dependentParentValue.substring(0, 12);
				}
			}

			DbSearchExpression srchExpr = new DbSearchExpression();
			DbSearchCriterion filterByParentValue = new DbSearchCriterion(nextLevelField, DbCompareOperand.LIKE,
					compareValue + VC.PERCENT_OPERATOR);
			DbSearchCriterion filterByNextLevelField = new DbSearchCriterion(VC.LEVEL, DbCompareOperand.EQUAL,
					nextLevel);
			DbSearchCriterion filterByCodeValue = new DbSearchCriterion(nextLevelField, DbCompareOperand.LIKE,
					codeItemValue + VC.PERCENT_OPERATOR);

			srchExpr.addDbSearchItem(filterByParentValue).addDbSearchItem(filterByNextLevelField)
					.addDbSearchItem(filterByCodeValue);
			foundData = svr.getObjects(srchExpr, SvReader.getTypeIdByName(VC.LOCATION), null, 0, 0);
		}
		return foundData;
	}

	protected DbDataArray searchForDependentDbDataObjects(String parentCode, String codeListName, SvReader svr)
			throws SvException {
		DbDataArray itemsFound = null;
		DbSearchExpression srchExpr = new DbSearchExpression();
		DbSearchCriterion filterByParentCodeValue = new DbSearchCriterion(VC.PARENT_CODE_VALUE, DbCompareOperand.EQUAL,
				codeListName);
		DbSearchCriterion filterByCodeValue = new DbSearchCriterion(VC.CODE_VALUE, DbCompareOperand.LIKE,
				parentCode + VC.PERCENT_OPERATOR);
		srchExpr.addDbSearchItem(filterByParentCodeValue).addDbSearchItem(filterByCodeValue);

		DbDataArray searchResult = svr.getObjects(srchExpr, svCONST.OBJECT_TYPE_CODE, null, 0, 0);
		if (!searchResult.getItems().isEmpty()) {
			itemsFound = searchResult;
			String userLocale = svr.getUserLocaleId(svr.getInstanceUser());
			for (DbDataObject tempCodeItemFound : itemsFound.getItems()) {
				String translatedCodeItem = I18n.getText(userLocale,
						tempCodeItemFound.getVal(VC.LABEL_CODE).toString());
				tempCodeItemFound.setVal(VC.LBL_TRANSL, translatedCodeItem);
			}
		}
		return itemsFound;
	}

	/**
	 * Method that filters dependent locations with the logged in user's attached
	 * SVAROG_ORG_UNITS
	 * 
	 * @param locations
	 * @param unitNames
	 * @return
	 */
	public DbDataArray filterDependentLocationsByOrgUnit(DbDataArray locations, List<String> unitNames) {
		DbDataArray filteredLocations = new DbDataArray();
		String locationCodeValue = VC.EMPTY_STRING;
		for (DbDataObject location : locations.getItems()) {
			locationCodeValue = location.getAsString(VC.CODE_VALUE);
			for (String unitName : unitNames) {
				if (unitName.startsWith(locationCodeValue) || locationCodeValue.startsWith(unitName)) {
					filteredLocations.addDataItem(location);
					break;
				}
			}
		}
		return filteredLocations;
	}

	/**
	 * Find the link for given objects ids and link name Object1 must be Entity or
	 * Village Object2 must be Disaster Claim
	 * 
	 * @param linkObjId1 entity/village object id
	 * @param linkObjId2 disaster claim object id
	 * @param linkName   name of the link between the two objects
	 * @param SvReader
	 * @return DbDataObject
	 */
	public static DbDataObject findLink(Long linkObjId1, Long linkObjId2, String linkName, SvReader svr)
			throws SvException {
		DbDataObject result = null;
		DbSearchExpression expr = new DbSearchExpression();
		DbDataObject dbtLink = SvReader.getDbt(svCONST.OBJECT_TYPE_LINK);
		if (linkName != null && linkName.trim().length() > 2) {
			long linkTypeId = findLinkTypeId(linkName, svr);
			if (linkObjId1 != 0L && linkObjId2 != 0L && linkTypeId != 0L) {
				DbSearchCriterion dbc1 = new DbSearchCriterion(VC.LINK_OBJ_ID_1, DbCompareOperand.EQUAL, linkObjId1);
				DbSearchCriterion dbc2 = new DbSearchCriterion(VC.LINK_OBJ_ID_2, DbCompareOperand.EQUAL, linkObjId2);
				DbSearchCriterion dbc3 = new DbSearchCriterion(VC.LINK_TYPE_ID, DbCompareOperand.EQUAL, linkTypeId);
				expr.addDbSearchItem(dbc1).addDbSearchItem(dbc2).addDbSearchItem(dbc3);
				DbQueryObject dqo = new DbQueryObject(dbtLink, expr, null, null);
				DbDataArray objects = svr.getObjects(dqo, 0, 0);
				if (objects.size() == 1) {
					result = objects.get(0);
				}
			}
		}
		return result;
	}

	/**
	 * Find 'link_type' for given linkName
	 * 
	 * @param linkName name of the link
	 * @param SvReader
	 * @return String
	 */
	private static long findLinkTypeId(String linkName, SvReader svr) throws SvException {
		Long result = 0L;
		if (linkName != null && linkName.trim().length() > 2) {
			DbSearchExpression expr = new DbSearchExpression();
			DbDataObject dbtLinkType = SvReader.getDbt(svCONST.OBJECT_TYPE_LINK_TYPE);
			DbSearchCriterion dbc = new DbSearchCriterion(VC.LINK_TYPE, DbCompareOperand.EQUAL, linkName);
			expr.addDbSearchItem(dbc);
			DbQueryObject dqo = new DbQueryObject(dbtLinkType, expr, null, null);
			DbDataArray objects = svr.getObjects(dqo, 0, 0);
			if (objects.size() == 1) {
				result = objects.get(0).getObjectId();
			}
		}
		return result;
	}

	public List<Long> findChildCalculationsIdsForGivenParentId(Long parentId, String childTableName, SvReader svr)
			throws SvException {
		DbDataArray items = svr.getObjectsByParentId(parentId, SvReader.getTypeIdByName(childTableName), null);
		List<Long> calculationsIds = new ArrayList<>();

		for (DbDataObject item : items.getItems()) {
			DbDataArray dba = svr.getObjectsByParentId(item.getObjectId(),
					SvReader.getTypeIdByName(VC.CLAIM_CALCULATION), null);
			if (dba.size() == 1) {
				calculationsIds.add(dba.get(0).getObjectId());
			}
		}
		return calculationsIds;
	}

	/**
	 * @param unit1 (assetItemClaim:unit)
	 * @param unit2 (assetItemType:unit)
	 * @throws SvException
	 */
	public static DbDataObject findConverter(Object unit1, Object unit2, SvReader svr) throws SvException {
		DbDataObject dbo = null;
		DbSearchExpression expr = new DbSearchExpression();
		DbSearchCriterion dbc1 = new DbSearchCriterion(VC.UNIT_1, DbCompareOperand.EQUAL, unit1);
		DbSearchCriterion dbc2 = new DbSearchCriterion(VC.UNIT_2, DbCompareOperand.EQUAL, unit2);
		expr.addDbSearchItem(dbc1).addDbSearchItem(dbc2);
		DbDataArray dba = svr.getObjects(expr, SvReader.getTypeIdByName(VC.UNIT_TYPE_CONV), null, 0, 0);

		if (!dba.isEmpty())
			dbo = dba.get(0);

		return dbo;
	}

	/**
	 * Method that returns the label text when provided code value and codelist name
	 * 
	 * @param code
	 * @param codelistName
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public String findLabelNameByCode(String code, String codelistName, SvReader svr) throws SvException {
		String labelCode = VC.EMPTY_STRING;
		String labelText = VC.EMPTY_STRING;
		DbSearchExpression srchExpr = new DbSearchExpression();
		DbSearchCriterion filterByParentCodeValue = new DbSearchCriterion(VC.PARENT_CODE_VALUE, DbCompareOperand.EQUAL,
				codelistName);
		DbSearchCriterion filterByCodeValue = new DbSearchCriterion(VC.CODE_VALUE, DbCompareOperand.EQUAL, code);
		srchExpr.addDbSearchItem(filterByParentCodeValue).addDbSearchItem(filterByCodeValue);
		DbDataArray searchResult = svr.getObjects(srchExpr, svCONST.OBJECT_TYPE_CODE, null, 0, 0);
		DbDataObject dbo = null;
		if (!searchResult.getItems().isEmpty()) {
			dbo = searchResult.get(0);
			labelCode = dbo.getVal(VC.LABEL_CODE).toString();
			DbSearchExpression srchExpr2 = new DbSearchExpression();
			DbSearchCriterion filterByLabelCode = new DbSearchCriterion(VC.LABEL_CODE, DbCompareOperand.EQUAL,
					labelCode);
			srchExpr2.addDbSearchItem(filterByLabelCode);
			DbDataArray searchResult2 = svr.getObjects(srchExpr2, svCONST.OBJECT_TYPE_LABEL, null, 0, 0);
			String userLocale = svr.getUserLocaleId(svr.getInstanceUser());
			if (searchResult2 != null) {
				DbDataObject dbo2 = searchResult2.get(0);
				String translatedCodeItem = I18n.getText(userLocale, dbo2.getVal(VC.LABEL_CODE).toString());
				dbo2.setVal(VC.LABEL_TEXT, translatedCodeItem);
				labelText = dbo2.getVal(VC.LABEL_TEXT).toString();
			}
		}
		return labelText;
	}

	/**
	 * Method that translates COMMODITY OR ASSET field by locale
	 * 
	 * @param assetType
	 * @param locale
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public String getAssetTypeTranslatedName(DbDataObject assetType, String locale, SvReader svr) throws SvException {
		String result = VC.EMPTY_STRING;
		String translatedType = VC.EMPTY_STRING;
		String translatedCategory = VC.EMPTY_STRING;
		String translatedSubsector = VC.EMPTY_STRING;
		translatedSubsector = findLabelNameByCodeAndLocale(assetType.getVal(VC.SUBSECTOR).toString(),
				VC.SUBSECTOR_CODELIST, locale, svr);
		translatedCategory = findLabelNameByCodeAndLocale(assetType.getVal(VC.CATEGORY).toString(),
				VC.SUBSECTOR_CATEGORY, locale, svr);
		result = translatedSubsector + ", " + translatedCategory;
		if (assetType.getVal(VC.type) != null) {
			translatedType = findLabelNameByCodeAndLocale(assetType.getVal(VC.type).toString(), VC.ASSET_TYPE_TYPE,
					locale, svr);
			result = result + ", " + translatedType;
		}
		return result;
	}

	/**
	 * Method that translates subsector names by locale
	 * 
	 * @param assetType
	 * @param locale
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public String getTranslatedSubsector(String labelCode, SvReader svr) throws SvException {
		String locale = svr.getUserLocaleId(svr.getInstanceUser());
		String translatedCodeItem = I18n.getText(locale, labelCode);
		return translatedCodeItem;
	}

	/**
	 * Method that adds label codes from asset_claim fields for
	 * damaged_destroyed_units section into a list
	 * 
	 * @return ArrayList
	 */
	public ArrayList<String> getAssetClaimDamagedDestoyedUnitsSectionLabelCodes(String category) {
		ArrayList<String> result = new ArrayList<String>();
		result.add("asset_claim.property_name");
		result.add("asset_claim.commodity_or_asset");
		result.add("unit");
		result.add("asset_claim.units_before");
		result.add("cld_basic.damaged_units");
		if (!category.equals(VC.codeValue_51)) {
			result.add("cld_basic.destroyed_units");
		}
		return result;
	}

	/**
	 * Method that adds label codes from asset_claim fields for
	 * asset_claim_location_info section into a list
	 * 
	 * @return ArrayList
	 */
	public ArrayList<String> getAssetClaimLocationInfoSectionLabelCodes() {
		ArrayList<String> result = new ArrayList<String>();
		result.add("asset_claim.location");
		result.add("asset_claim.cadastral_munic");
		result.add("asset_claim.cadastral_division");
		result.add("asset_claim.cadastral_parcel");
		result.add("asset_claim.latitude");
		result.add("asset_claim.longitude");
		return result;
	}

	/**
	 * Extension of the findLabelNameByCode method with additional filtering by
	 * locale
	 * 
	 * @param code
	 * @param codelistName
	 * @param locale
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public String findLabelNameByCodeAndLocale(String code, String codelistName, String locale, SvReader svr)
			throws SvException {
		String labelCode = VC.EMPTY_STRING;
		String labelText = VC.EMPTY_STRING;
		DbSearchExpression srchExpr = new DbSearchExpression();
		DbSearchCriterion filterByParentCodeValue = new DbSearchCriterion(VC.PARENT_CODE_VALUE, DbCompareOperand.EQUAL,
				codelistName);
		DbSearchCriterion filterByCodeValue = new DbSearchCriterion(VC.CODE_VALUE, DbCompareOperand.EQUAL, code);
		srchExpr.addDbSearchItem(filterByParentCodeValue).addDbSearchItem(filterByCodeValue);
		DbDataArray searchResult = svr.getObjects(srchExpr, svCONST.OBJECT_TYPE_CODE, null, 0, 0);
		DbDataObject dbo = null;
		if (!searchResult.isEmpty()) {
			dbo = searchResult.get(0);
			labelCode = dbo.getVal(VC.LABEL_CODE).toString();
			DbSearchExpression srchExpr2 = new DbSearchExpression();
			DbSearchCriterion dbCrit1 = new DbSearchCriterion(VC.LABEL_CODE, DbCompareOperand.EQUAL, labelCode);
			DbSearchCriterion dbCrit2 = new DbSearchCriterion(VC.LOCALE_ID, DbCompareOperand.EQUAL, locale);
			srchExpr2.addDbSearchItem(dbCrit1).addDbSearchItem(dbCrit2);
			DbDataArray searchResult2 = svr.getObjects(srchExpr2, svCONST.OBJECT_TYPE_LABEL, null, 0, 0);
			if (!searchResult2.isEmpty()) {
				DbDataObject dbo2 = searchResult2.get(0);
				labelText = dbo2.getVal(VC.LABEL_TEXT).toString();
			}
		}

		return labelText;
	}

	public DbDataArray getObjectsByDenotmField(String searchTableName, String searchDenormFieldName, Long objectId,
			SvReader svr) throws SvException {
		DbDataArray dba = searchDbObjectsBySingleFilter(SvReader.getTypeIdByName(searchTableName),
				searchDenormFieldName, objectId, svr);
		return dba;
	}

	public DbDataArray findDALCalculationArray(String dal_by, Long disasterObjId, Long assetClaimObjId,
			Long disasterClaimId, String subsector, String region, SvReader svr) throws SvException {
		DbSearchExpression srchExpr = new DbSearchExpression();

		if (!Objects.isNull(region)) {
			DbSearchCriterion crit = new DbSearchCriterion(VC.REGION, DbCompareOperand.EQUAL, region);
			srchExpr.addDbSearchItem(crit);
		}
		if (!Objects.isNull(disasterObjId)) {
			DbSearchCriterion crit = new DbSearchCriterion(VC.DISASTER_ID, DbCompareOperand.EQUAL, disasterObjId);
			srchExpr.addDbSearchItem(crit);
		}
		if (!Objects.isNull(disasterClaimId)) {
			DbSearchCriterion crit = new DbSearchCriterion(VC.DISASTER_CLAIM_ID, DbCompareOperand.EQUAL,
					disasterClaimId);
			srchExpr.addDbSearchItem(crit);
		}
		if (!Objects.isNull(assetClaimObjId)) {
			DbSearchCriterion crit = new DbSearchCriterion(VC.ASSET_CLAIM_ID, DbCompareOperand.EQUAL, assetClaimObjId);
			srchExpr.addDbSearchItem(crit);
		}
		if (!Objects.isNull(subsector)) {
			DbSearchCriterion crit = new DbSearchCriterion(VC.SUBSECTOR, DbCompareOperand.EQUAL, subsector);
			srchExpr.addDbSearchItem(crit);
		}

		DbSearchCriterion crit1 = new DbSearchCriterion(VC.DAL_BY, DbCompareOperand.EQUAL, dal_by);
		srchExpr.addDbSearchItem(crit1);

		DbDataArray dba = svr.getObjects(srchExpr, SvReader.getTypeIdByName(VC.DAL), null, 0, 0);

		return dba;
	}

	public DbDataObject findDALCalculationObject(String dal_by, Long disasterObjId, Long assetClaimObjId,
			Long disasterClaimId, String subsector, String region, SvReader svr) throws SvException {
		DbDataObject dbo = null;
		DbDataArray dba = findDALCalculationArray(dal_by, disasterObjId, assetClaimObjId, disasterClaimId, subsector,
				region, svr);
		if (!dba.isEmpty()) {
			dbo = dba.get(0);
		}

		return dbo;
	}

	public DbDataObject findDALSubsectorObjectByParentId(DbDataObject dal, SvReader svr) throws SvException {
		String subsectorDalTableName = findDALSubsectorTableName(dal.getVal(VC.SUBSECTOR).toString());
		DbDataArray dba = svr.getObjectsByParentId(dal.getObjectId(), SvReader.getTypeIdByName(subsectorDalTableName),
				null);
		DbDataObject subsector = null;
		if (dba.size() == 1) {
			subsector = dba.get(0);
		}
		return subsector;
	}

	private String findDALSubsectorTableName(String subsector) {
		String subsectorDalTableName = VC.EMPTY_STRING;
		switch (subsector) {
		case VC.codeValue_1:
			subsectorDalTableName = VC.DAL_CROPS;
			break;
		case VC.codeValue_2:
			subsectorDalTableName = VC.DAL_LIVESTOCK;
			break;
		case VC.codeValue_3:
			subsectorDalTableName = VC.DAL_AQUACULTURE;
			break;
		case VC.codeValue_4:
			subsectorDalTableName = VC.DAL_FISHERIES;
			break;
		case VC.codeValue_5:
			subsectorDalTableName = VC.DAL_FORESTRY;
			break;
		default:
			break;
		}
		return subsectorDalTableName;
	}

	public List<String> findAllRegionsInGivenDALCalcByDisasterId(DbDataArray allDALCalc, Long l, SvReader svr) {
		List<String> regions = new ArrayList<String>();
		for (DbDataObject calc : allDALCalc.getItems()) {
			if (!Objects.isNull(calc.getVal(VC.DISASTER_ID)) && !Objects.isNull(calc.getVal(VC.REGION))) {
				if (calc.getVal(VC.DISASTER_ID).equals(l)) {
					String region = calc.getVal(VC.REGION).toString();
					if (!regions.contains(region)) {
						regions.add(region);
					}
				}
			}
		}
		return regions;
	}

	public List<Long> findAllClaimsInGivenDALCalcByDisasterId(DbDataArray allDALCalc, Long l, SvReader svr) {
		List<Long> claims = new ArrayList<Long>();
		for (DbDataObject calc : allDALCalc.getItems()) {
			if (!Objects.isNull(calc.getVal(VC.DISASTER_ID)) && !Objects.isNull(calc.getVal(VC.DISASTER_CLAIM_ID))) {
				if (calc.getVal(VC.DISASTER_ID).equals(l)) {
					Long claim = (Long) calc.getVal(VC.DISASTER_CLAIM_ID);
					if (!claims.contains(claim)) {
						claims.add(claim);
					}
				}
			}
		}
		return claims;
	}

	public boolean chekIfCalculationsAreEqual(DbDataObject dal, DbDataArray calculations, SvReader svr)
			throws SvException {
		boolean haveChanges = false;
		DbDataObject newDAL = calculations.get(0);
		ArrayList<String> calculationFieldsArrayList = new ArrayList<String>();
		Collections.addAll(calculationFieldsArrayList, VC.STORED_INP_DSTR, VC.LCU_STORED_INP_DSTR, VC.LCU_PRODUCTS_DSTR,
				VC.LCU_ASSETS_DAMAGE, VC.LCU_TOTAL_DAMAGE, VC.LCU_PRODUCTION_LOSS, VC.MAINTENANCE_PDC,
				VC.LCU_TOTAL_LOSS);
		haveChanges = checkIfHasChangeForMultipleFields(dal, newDAL, calculationFieldsArrayList);
		if (!haveChanges) {
			DbDataObject newDALSubsector = calculations.get(1);
			DbDataObject dalSubsector = new DbReader().findDALSubsectorObjectByParentId(dal, svr);
			if (!Objects.isNull(dalSubsector)) {
				String subsector = dal.getVal(VC.SUBSECTOR).toString();
				switch (subsector) {
				case VC.codeValue_1:
					// crops
					ArrayList<String> cropsFieldsArrayList = new ArrayList<String>();
					Collections.addAll(cropsFieldsArrayList, VC.SOD_CROPS, VC.LCU_SOD_CROPS, VC.REPLACEMENT_VALUE,
							VC.SID_SEEDS, VC.SID_FERTILIZER, VC.SID_PESTICIDES, VC.AREA_FULLY_DSTR,
							VC.AREA_PARTIALLY_DSTR, VC.YIELD_LOSS, VC.TONE_LOSS_PRODUCTION);
					haveChanges = checkIfHasChangeForMultipleFields(dalSubsector, newDALSubsector,
							cropsFieldsArrayList);
					break;
				case VC.codeValue_2:
					// livestock
					ArrayList<String> livestockFieldsArrayList = new ArrayList<String>();
					Collections.addAll(livestockFieldsArrayList, VC.ANIMALS_KILLED, VC.AVERAGE_WEIGHT_DEAD,
							VC.LCU_ANIMALS_KILLED, VC.STORED_MEAT_DSTR, VC.STORED_MILK_DSTR, VC.OTHER_PRODUCTS_DSTR,
							VC.ANIMALS_INJURED, VC.MEAT_PRODUCTION_LOST, VC.MILK_PRODUCTION_LOST,
							VC.OTHER_PRODUCTS_LOST);
					haveChanges = checkIfHasChangeForMultipleFields(dalSubsector, newDALSubsector,
							livestockFieldsArrayList);
					break;
				case VC.codeValue_3:
					// aquaculture
					ArrayList<String> aquacultureFieldsArrayList = new ArrayList<String>();
					Collections.addAll(aquacultureFieldsArrayList, VC.SD_FISH_AND_PRODUCTS, VC.LPF_LB_PONDS,
							VC.LPF_LB_PENS_TANKS, VC.LPF_WS_CAGES_PENS);
					haveChanges = checkIfHasChangeForMultipleFields(dalSubsector, newDALSubsector,
							aquacultureFieldsArrayList);
					break;
				case VC.codeValue_4:
					// fishery
					ArrayList<String> fisheryFieldsArrayList = new ArrayList<String>();
					Collections.addAll(fisheryFieldsArrayList, VC.SD_FISH_AND_PRODUCTS, VC.FSHNG_BOATS_DSTR_SSP,
							VC.FSHNG_BOATS_DSTR_LSP, VC.AVERAGE_DAILY_FCPB, VC.DAYS_NO_EMBARKMENT,
							VC.TONE_PRODUCTION_LOSS);
					haveChanges = checkIfHasChangeForMultipleFields(dalSubsector, newDALSubsector,
							fisheryFieldsArrayList);
					break;
				case VC.codeValue_5:
					// forestry
					ArrayList<String> forestryFieldsArrayList = new ArrayList<String>();
					Collections.addAll(forestryFieldsArrayList, VC.STORED_WOOD_DSTR, VC.OTHER_PRODUCTS_DSTR,
							VC.MASHINERY_DAMAGE, VC.REPLACEMENT_PRICE, VC.AREA_DSTR, VC.PRODUCTION_LOSS);
					haveChanges = checkIfHasChangeForMultipleFields(dalSubsector, newDALSubsector,
							forestryFieldsArrayList);
					break;
				default:
					break;
				}
			}
		}
		return haveChanges;
	}

	public Long findLocationObject(String fieldName, String fieldValue, String level, SvReader svr) throws SvException {
		Long objId = 0L;

		if (!fieldName.equals(VC.EMPTY_STRING) && !fieldValue.equals(VC.EMPTY_STRING)) {
			DbDataArray dba = new DbDataArray();
			DbSearchExpression srchExpr = new DbSearchExpression();
			DbSearchCriterion crit1 = new DbSearchCriterion(VC.LEVEL, DbCompareOperand.EQUAL, level);
			DbSearchCriterion crit2 = new DbSearchCriterion(fieldName, DbCompareOperand.EQUAL, fieldValue);

			srchExpr.addDbSearchItem(crit1).addDbSearchItem(crit2);

			dba = svr.getObjects(srchExpr, SvReader.getTypeIdByName(VC.LOCATION), null, 0, 0);
			if (dba.size() == 1) {
				DbDataObject dbo = dba.get(0);
				objId = dbo.getObjectId();
			}
		}

		return objId;
	}

	/**
	 * Method that returns full location name given LOCATION OBJECT ID
	 * 
	 * @param objId
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public String findLocationFullName(long objId, SvReader svr) throws SvException {
		String locationFullName = VC.EMPTY_STRING;
		String name;

		DbDataObject locationDataObject = svr.getObjectById(objId, SvReader.getTypeIdByName(VC.LOCATION), null);
		if (!Objects.isNull(locationDataObject)) {
			if (!Objects.isNull(locationDataObject.getVal(VC.LEVEL_1))) {
				name = findLabelNameByCode(locationDataObject.getVal(VC.LEVEL_1).toString(), VC.STATE, svr);
				locationFullName = name;
			}
			if (!Objects.isNull(locationDataObject.getVal(VC.LEVEL_2))) {
				name = findLabelNameByCode(locationDataObject.getVal(VC.LEVEL_2).toString(), VC.REGION, svr);
				locationFullName = locationFullName + ", " + name;
			}
			if (!Objects.isNull(locationDataObject.getVal(VC.LEVEL_3))) {
				name = findLabelNameByCode(locationDataObject.getVal(VC.LEVEL_3).toString(), VC.MUNICIPALITY, svr);
				locationFullName = locationFullName + ", " + name;
			}
			if (!Objects.isNull(locationDataObject.getVal(VC.LEVEL_4))) {
				name = findLabelNameByCode(locationDataObject.getVal(VC.LEVEL_4).toString(), VC.COMMUNITY, svr);
				locationFullName = locationFullName + ", " + name;
			}
			if (!Objects.isNull(locationDataObject.getVal(VC.LEVEL_5))) {
				name = findLabelNameByCode(locationDataObject.getVal(VC.LEVEL_5).toString(), VC.VILLAGE, svr);
				locationFullName = locationFullName + ", " + name;
			}
			if (!Objects.isNull(locationDataObject.getVal(VC.LEVEL_6))) {
				name = findLabelNameByCode(locationDataObject.getVal(VC.LEVEL_6).toString(), VC.NEIGHBORHOOD, svr);
				locationFullName = locationFullName + ", " + name;
			}
		}

		return locationFullName;
	}

	/**
	 * Helper method that fetches label text for a territorial unit and concatenates
	 * to the stringbuilder
	 * 
	 * @param locationFullName
	 * @param locationDataObject
	 * @param level
	 * @param terrUnit
	 * @param locale
	 * @param svr
	 * @throws SvException
	 */
	public void concatLocationNameByCodeAndLocale(StringBuilder locationFullName, DbDataObject locationDataObject,
			String level, String terrUnit, String locale, SvReader svr) throws SvException {
		String name = VC.EMPTY_STRING;
		if (locationDataObject.getVal(level) != null) {
			name = findLabelNameByCodeAndLocale(locationDataObject.getVal(level).toString(), terrUnit, locale, svr);
			locationFullName = locationFullName.append(", ").append(name);
		}
	}

	/**
	 * Method that returns full location name given LOCATION OBJECT ID and locale
	 * 
	 * @param objId
	 * @param locale
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public String findLocationFullNameWithLocale(long objId, String locale, SvReader svr) throws SvException {
		StringBuilder locationFullName = new StringBuilder();
		DbDataObject locationDataObject = svr.getObjectById(objId, SvReader.getTypeIdByName(VC.LOCATION), null);
		if (locationDataObject != null) {
			concatLocationNameByCodeAndLocale(locationFullName, locationDataObject, VC.LEVEL_1, VC.STATE, locale, svr);
			concatLocationNameByCodeAndLocale(locationFullName, locationDataObject, VC.LEVEL_2, VC.REGION, locale, svr);
			concatLocationNameByCodeAndLocale(locationFullName, locationDataObject, VC.LEVEL_3, VC.MUNICIPALITY, locale,
					svr);
			concatLocationNameByCodeAndLocale(locationFullName, locationDataObject, VC.LEVEL_4, VC.COMMUNITY, locale,
					svr);
			concatLocationNameByCodeAndLocale(locationFullName, locationDataObject, VC.LEVEL_5, VC.VILLAGE, locale,
					svr);
			concatLocationNameByCodeAndLocale(locationFullName, locationDataObject, VC.LEVEL_6, VC.NEIGHBORHOOD, locale,
					svr);
		}
		return locationFullName.delete(0, 2).toString();
	}

	/**
	 * Method that returns the LOCATION OBJECT ID when given the code value
	 * 
	 * @param codeItemValue
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public Long findLocationObjectId(String codeItemValue, SvReader svr) throws SvException {
		Long obj_id = 0L;
		int levelSize = codeItemValue.length();
		String fieldName = VC.EMPTY_STRING;
		String level = VC.EMPTY_STRING;

		switch (levelSize) {
		case 12:
			level = VC.codeValue_6;
			fieldName = VC.LEVEL_6;
			break;
		case 10:
			level = VC.codeValue_5;
			fieldName = VC.LEVEL_5;
			break;
		case 8:
			level = VC.codeValue_4;
			fieldName = VC.LEVEL_4;
			break;
		case 6:
			level = VC.codeValue_3;
			fieldName = VC.LEVEL_3;
			break;
		case 4:
			level = VC.codeValue_2;
			fieldName = VC.LEVEL_2;
			break;
		case 2:
			level = VC.codeValue_1;
			fieldName = VC.LEVEL_1;
			break;
		}

		if (!level.equals(VC.EMPTY_STRING) && !fieldName.equals(VC.EMPTY_STRING)) {
			obj_id = findLocationObject(fieldName, codeItemValue, level, svr);
		}
		return obj_id;
	}

	/**
	 * Method that returns the associated CLD table given the category
	 * 
	 * @param category
	 * @param svr
	 * @return
	 * @throws NumberFormatException
	 * @throws SvException
	 */
	public String findAdditionalTableName(String category, SvReader svr) throws NumberFormatException, SvException {
		String tableName = VC.EMPTY_STRING;
		switch (category) {
		case VC.codeValue_11:
			tableName = VC.CLD_CROPS_ANNUAL;
			break;
		case VC.codeValue_12:
			tableName = VC.CLD_CROPS_PERENNIAL;
			break;
		case VC.codeValue_21:
			tableName = VC.CLD_LIVESTOCK;
			break;
		case VC.codeValue_31:
			tableName = VC.CLD_AQUACULTURE;
			break;
		case VC.codeValue_41:
			tableName = VC.CLD_FISHERY;
			break;
		case VC.codeValue_51:
			tableName = VC.CLD_FORESTRY;
			break;
		case VC.codeValue_61:
		case VC.codeValue_62:
		case VC.codeValue_63:
		case VC.codeValue_64:
			tableName = VC.CLD_ITEMS;
			break;
		}
		return tableName;
	}

	public List<String> findDisasterRegions(DbDataObject disaster, SvReader svr) throws SvException {
		List<String> regions = new ArrayList<>();
		DbDataObject location = new DbDataObject();
		String region = VC.EMPTY_STRING;
		DbDataArray claims = svr.getObjectsByParentId(disaster.getObjectId(),
				SvReader.getTypeIdByName(VC.DISASTER_CLAIM), null);
		for (DbDataObject claim : claims.getItems()) {
			location = svr.getObjectById(Long.parseLong(claim.getVal(VC.LOCATION_OBJ_ID).toString()),
					SvReader.getTypeIdByName(VC.LOCATION), null);
			if (!Objects.isNull(location)) {
				region = location.getVal(VC.LEVEL_2).toString();
				if (!regions.contains(region)) {
					regions.add(region);
				}
			}
		}
		return regions;
	}

	public DbDataObject getPermissionPerUserOrUserGroup(DbDataObject dboUserGroup, String permissionCode, SvReader svr)
			throws SvException {
		DbDataObject dboAcl = null;
		DbDataObject dbtAcl = SvCore.getDbt(svCONST.OBJECT_TYPE_ACL);
		DbDataObject dbtSidAcl = SvCore.getDbt(svCONST.OBJECT_TYPE_SID_ACL);
		DbDataObject dbtSvarogUserOrUserGroup = SvCore.getDbt(svCONST.OBJECT_TYPE_GROUP);
		DbSearchCriterion dsc1 = new DbSearchCriterion(VC.LABEL_CODE, DbCompareOperand.EQUAL, permissionCode);
		DbSearchCriterion dsc2 = new DbSearchCriterion(VC.GROUP_NAME, DbCompareOperand.EQUAL,
				dboUserGroup.getVal(VC.GROUP_NAME));
		DbQueryObject dqoAcl = new DbQueryObject(dbtAcl, dsc1, DbJoinType.INNER, null, LinkType.CUSTOM_FREETEXT, null,
				null);
		dqoAcl.setCustomFreeTextJoin(" on tbl0.OBJECT_ID = tbl1.ACL_OBJECT_ID ");
		DbQueryObject dqoSidAcl = new DbQueryObject(dbtSidAcl, null, DbJoinType.INNER, null, LinkType.CUSTOM_FREETEXT,
				null, null);
		dqoSidAcl.setCustomFreeTextJoin(" on tbl2.OBJECT_ID = tbl1.SID_OBJECT_ID ");
		DbQueryObject dqoSvarogUserOrUserGroup = new DbQueryObject(dbtSvarogUserOrUserGroup, dsc2, null, null);
		dqoAcl.setIsReturnType(true);
		DbQueryExpression dqe = new DbQueryExpression();
		dqe.addItem(dqoAcl);
		dqe.addItem(dqoSidAcl);
		dqe.addItem(dqoSvarogUserOrUserGroup);
		DbDataArray result = svr.getObjects(dqe, null, null);
		if (!result.isEmpty()) {
			dboAcl = result.get(0);
		}
		return dboAcl;
	}

	/**
	 * Simple help method for fetching DB object by single filter
	 * 
	 * @param objectType
	 * @param columnName
	 * @param columnValue
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public DbDataObject searchDbObjectBySingleFilter(Long objectType, String columnName, Object columnValue,
			SvReader svr) {
		return searchDbObjectBySingleFilter(DbCompareOperand.EQUAL, objectType, columnName, columnValue, svr);
	}

	/**
	 * Simple method for searching object by single filter
	 * 
	 * @param objectType
	 * @param columnName
	 * @param value
	 * @param svr
	 * @return
	 */
	public DbDataObject searchDbObjectBySingleFilter(DbCompareOperand operand, Long objectType, String columnName,
			Object value, SvReader svr) {
		DbDataObject dbo = null;
		try {
			DbSearchCriterion cr1 = new DbSearchCriterion(columnName, operand, value);
			DbDataArray arrFoundDbObjects = svr.getObjects(cr1, objectType, null, 1, 0);
			if (!arrFoundDbObjects.isEmpty()) {
				dbo = arrFoundDbObjects.get(0);
			}
		} catch (SvException e) {
			log4j.error(e);
		}
		return dbo;
	}

	/**
	 * Simple help method for fetching DB objects by single filter
	 * 
	 * @param objectType
	 * @param columnName
	 * @param columnValue
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public DbDataArray searchDbObjectsBySingleFilter(Long objectType, String columnName, Object columnValue,
			SvReader svr) {
		return searchDbObjectsBySingleFilter(DbCompareOperand.EQUAL, objectType, columnName, columnValue, svr);
	}

	/**
	 * Simple method for searching objects by single filter
	 * 
	 * @param objectType
	 * @param columnName
	 * @param value
	 * @param svr
	 * @return
	 */
	public DbDataArray searchDbObjectsBySingleFilter(DbCompareOperand operand, Long objectType, String columnName,
			Object value, SvReader svr) {
		DbDataArray arrFoundDbObjects = null;
		try {
			DbSearchCriterion cr1 = new DbSearchCriterion(columnName, operand, value);
			arrFoundDbObjects = svr.getObjects(cr1, objectType, null, 0, 0);
		} catch (SvException e) {
			log4j.error(e);
		}
		return arrFoundDbObjects;
	}

	public boolean checkIfUserHasAdmGroup(DbDataObject dboUser, SvReader svr) throws SvException {
		boolean result = false;
		DbDataArray dba = svr.getUserGroups();
		ArrayList<DbDataObject> convertedAllGroups = dba.getItems();
		if (!convertedAllGroups.isEmpty()) {
			for (DbDataObject tempDefaultGroup : convertedAllGroups) {
				if ((tempDefaultGroup.getVal(VC.GROUP_TYPE) != null
						&& tempDefaultGroup.getVal(VC.GROUP_TYPE).toString().equals(VC.ADMINISTRATORS))
						|| (tempDefaultGroup.getVal(VC.GROUP_NAME) != null
								&& tempDefaultGroup.getVal(VC.GROUP_NAME).toString().equals(VC.ADMINISTRATORS))) {
					result = true;
					break;
				}
			}
		}
		return result;
	}

	/**
	 * Method that checks if some user is related to proper permission key thorugh
	 * its session
	 * 
	 * @param actionPermissionKey The ACL key
	 * @param svr                 The SvReader instance
	 * @throws SvException
	 */
	public Boolean checkIfCurrentUserHasActionPermission(DbDataObject dboUser, String actionPermissionKey, SvReader svr)
			throws SvException {
		if (!svr.isAdmin()) {
			try (SvSecurity svs = new SvSecurity(svr)) {
				return checkIfDbDataArrayContainsPermission(svs.getPermissions(dboUser, svr), actionPermissionKey);
			}
		}
		return true;
	}

	/**
	 * Check if an DBDataArray of permissions contains a given ACL key
	 * 
	 * @param dbArrayPermissions
	 * @param permission
	 * @return
	 */
	public static boolean checkIfDbDataArrayContainsPermission(DbDataArray dbArrayPermissions, String permission) {
		boolean result = false;
		for (DbDataObject dbo : dbArrayPermissions.getItems()) {
			if (dbo.getVal(VC.LABEL_CODE).equals(permission)) {
				result = true;
				break;
			}
		}
		return result;
	}

	/**
	 * TODO
	 * 
	 * @param searchData
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public JsonArray generateCalculationObjectByMultipleCriteria2(JsonObject searchData, SvReader svr)
			throws SvException {
		JsonObject jObj = new JsonObject();
		JsonArray jArr = new JsonArray();
		DbSearchExpression expDlCumulative = new DbSearchExpression();
		DbQueryExpression dqe = new DbQueryExpression();
		String dal_by = VC.codeValue_3;
		Long disasterClaimObjId = 0L;
		Long entityObjId = 0L;
		Long disasterObjId = 0L;

		if (searchData.has(VC.DISASTER_CLAIM_ID)) {
			disasterClaimObjId = searchData.get(VC.DISASTER_CLAIM_ID).getAsLong();
		}
		if (searchData.has(VC.DISASTER_ID)) {
			disasterObjId = searchData.get(VC.DISASTER_ID).getAsLong();
		}
		if (searchData.has(VC.ENTITY_ID)) {
			entityObjId = searchData.get(VC.ENTITY_ID).getAsLong();
		}
		if (searchData.has(VC.SUBSECTOR)) {
			expDlCumulative.addDbSearchItem(new DbSearchCriterion(VC.SUBSECTOR, DbCompareOperand.EQUAL,
					searchData.get(VC.SUBSECTOR).getAsString()));
		}
		if ((disasterClaimObjId == 0L && entityObjId == 0L)
				|| searchData.getAsJsonObject().toString().equals(VC.EMPTY_OBJECT_STRING)) {
			dal_by = VC.codeValue_7;
		}

		// expDlCumulative.addDbSearchItem(new DbSearchCriterion(VC.PARENT_ID,
		// DbCompareOperand.EQUAL, ));

		DbDataObject dbtDlCumulative = SvCore.getDbt(SvReader.getTypeIdByName(VC.DL_CUMULATIVE));
		DbDataObject dbtDisasterClaim = SvCore.getDbt(SvReader.getTypeIdByName(VC.DISASTER_CLAIM));
		DbDataObject dbtDisaster = SvCore.getDbt(SvReader.getTypeIdByName(VC.DISASTER));
		DbDataObject dbtLink = SvReader.getDbt(svCONST.OBJECT_TYPE_LINK);

		// TBL0
		DbQueryObject dqoDlCumulative = new DbQueryObject(dbtDlCumulative, expDlCumulative, DbJoinType.INNER, null,
				LinkType.CUSTOM_FREETEXT, null, null);
		dqoDlCumulative.setCustomFreeTextJoin(" on tbl0.PARENT_ID = tbl1.OBJECT_ID ");
		dqe.addItem(dqoDlCumulative);
		// TBL1
		DbSearchCriterion critDisaster = null;
		DbSearchExpression expDisaster = new DbSearchExpression();
		if (disasterObjId != 0L) {
			critDisaster = new DbSearchCriterion(VC.OBJECT_ID, DbCompareOperand.EQUAL, disasterObjId);
			expDisaster.addDbSearchItem(critDisaster);
		}
		if (searchData.has(VC.YEAR)) {
			critDisaster = new DbSearchCriterion(VC.YEAR, DbCompareOperand.EQUAL,
					searchData.get(VC.YEAR).getAsString());
			expDisaster.addDbSearchItem(critDisaster);
		}
		DbQueryObject dqoDisaster = new DbQueryObject(dbtDisaster, null, DbJoinType.INNER, null,
				LinkType.CUSTOM_FREETEXT, null, null);
		if (!Objects.isNull(critDisaster)) {
			dqoDisaster = new DbQueryObject(dbtDisaster, expDisaster, DbJoinType.INNER, null, LinkType.CUSTOM_FREETEXT,
					null, null);
		}
		// TBL2
		if (dal_by.equals(VC.codeValue_3)) {
			dqoDisaster.setCustomFreeTextJoin(" on tbl1.OBJECT_ID = tbl2.PARENT_ID ");
			dqe.addItem(dqoDisaster);
			DbSearchCriterion critClaim = null;
			if (disasterClaimObjId != 0L) {
				critClaim = new DbSearchCriterion(VC.OBJECT_ID, DbCompareOperand.EQUAL, disasterClaimObjId);
			}
			DbQueryObject dqoClaim = new DbQueryObject(dbtDisasterClaim, critClaim, DbJoinType.INNER, null, null, null,
					null);
			if (entityObjId != 0L) {
				dqoClaim = new DbQueryObject(dbtDisasterClaim, critClaim, DbJoinType.INNER, null,
						LinkType.CUSTOM_FREETEXT, null, null);
				dqoClaim.setCustomFreeTextJoin(" on tbl2.OBJECT_ID = tbl3.LINK_OBJ_ID_2 ");
				dqe.addItem(dqoClaim);
				// TBL3
				DbSearchExpression expLink = new DbSearchExpression();
				DbSearchCriterion critLink1 = new DbSearchCriterion(VC.LINK_OBJ_ID_1, DbCompareOperand.EQUAL,
						entityObjId);
				DbSearchCriterion critLink2 = new DbSearchCriterion(VC.LINK_TYPE_ID, DbCompareOperand.EQUAL,
						findLinkTypeId(VC.ENTITY_DISASTER_CLAIM, svr));
				expLink.addDbSearchItem(critLink1).addDbSearchItem(critLink2);
				DbQueryObject dqoLink = new DbQueryObject(dbtLink, expLink, DbJoinType.INNER, null, null, null, null);
				dqe.addItem(dqoLink);
			} else {
				dqe.addItem(dqoClaim);
			}
		} else {
			dqoDisaster.setLinkToNextType(null);
			dqe.addItem(dqoDisaster);
		}

		DbDataArray result = svr.getObjects(dqe, null, null);
		for (DbDataObject dbo : result.getItems()) {
			jObj = new JsonObject();
			jObj.addProperty("DAL.LCU_TOTAL_DAMAGE", Double.valueOf(dbo.getVal("TBL0_LCU_TOTAL_DAMAGE").toString()));
			jObj.addProperty("DAL.LCU_TOTAL_LOSS", Double.valueOf(dbo.getVal("TBL0_LCU_TOTAL_LOSS").toString()));
			if (!Objects.isNull(dbo.getVal("TBL0_REGION"))) {
				jObj.addProperty("DAL.REGION",
						findLabelNameByCode(dbo.getVal("TBL0_REGION").toString(), VC.REGION, svr));
			}
			jObj.addProperty("DAL.SUBSECTOR", dbo.getVal("TBL0_SUBSECTOR").toString());
			jObj.addProperty("DAL.TYPE", dbo.getVal("TBL1_TYPE").toString());
			jObj.addProperty("DAL.TYPE_CODELIST", dbo.getVal("TBL1_TYPE_CODELIST").toString());
			jObj.addProperty("DAL.DATE_FROM", dbo.getVal("TBL1_DATE_FROM").toString());
			jObj.addProperty("DAL.DATE_TO", dbo.getVal("TBL1_DATE_TO").toString());
			jArr.add(jObj);
		}

		return jArr;
	}

	public JsonObject createCurrencyJsonObject(DbDataObject dbo, SvReader svr) throws SvException {
		JsonObject job = new JsonObject();
		job.addProperty("CURRENCY.PKID", dbo.getPkid());
		job.addProperty("CURRENCY.OBJECT_ID", dbo.getObjectId());
		String currency = VC.EMPTY_STRING;
		if (!Objects.isNull(dbo.getVal(VC.CURRENCY_CODE))) {
			currency = dbo.getVal(VC.CURRENCY_CODE).toString();
		}
		job.addProperty("CURRENCY.CURRENCY_CODE", currency);
		String reason = VC.EMPTY_STRING;
		if (!Objects.isNull(dbo.getVal(VC.REASON))) {
			reason = dbo.getVal(VC.REASON).toString();
		}
		job.addProperty("CURRENCY.REASON", reason);
		job.addProperty("CURRENCY.USER_ID", findUserFullName(dbo, svr));
		job.addProperty("CURRENCY.DT_INSERT", dbo.getDtInsert().toString().substring(0, 10));
		return job;
	}

	private String findUserFullName(DbDataObject dbo, SvReader svr) throws SvException {
		String fullName = VC.EMPTY_STRING;
		DbDataObject user = svr.getObjectById(dbo.getUserId(), svCONST.OBJECT_TYPE_USER, null);
		if (!Objects.isNull(user)) {
			fullName = user.getVal(VC.FIRST_NAME).toString() + " " + user.getVal(VC.LAST_NAME).toString();
		}
		return fullName;
	}

	public String generateLocationCode(String nextLocationParenCodeValue, String parentCode, SvReader svr)
			throws Exception {
		String newLocationCode = VC.EMPTY_STRING;
		DbSearchExpression srchExpr = new DbSearchExpression();
		DbSearchCriterion filterByParentCodeValue = new DbSearchCriterion(VC.PARENT_CODE_VALUE, DbCompareOperand.EQUAL,
				nextLocationParenCodeValue);
		DbSearchCriterion filterByCodeValue = new DbSearchCriterion(VC.CODE_VALUE, DbCompareOperand.LIKE,
				parentCode + VC.PERCENT_OPERATOR);
		srchExpr.addDbSearchItem(filterByParentCodeValue).addDbSearchItem(filterByCodeValue);
		DbDataArray locationCodes = svr.getObjects(srchExpr, svCONST.OBJECT_TYPE_CODE, null, 0, 0);

		String maxCodeValue = VC.codeValue_0;

		for (DbDataObject loc : locationCodes.getItems()) {
			String codeValue = loc.getVal(VC.CODE_VALUE).toString();
			if (Integer.parseInt(codeValue) > Integer.parseInt(maxCodeValue)) {
				maxCodeValue = codeValue;
			}
		}

		if (maxCodeValue.equals(VC.codeValue_0)) {
			newLocationCode = parentCode + "01";
		} else if (maxCodeValue.substring(maxCodeValue.length() - 2, maxCodeValue.length()).equals("99")) {
			throw new Exception("location.error.location_index_out_of_bounds");
		} else {
			if (maxCodeValue.substring(0, 1).equals(VC.codeValue_0)) {
				newLocationCode = "0";
			}
			newLocationCode = newLocationCode + String.valueOf(Integer.parseInt(maxCodeValue) + 1);
		}

		return newLocationCode;
	}

	public Long findCodelistObjectId(String parentLabelValue, SvReader svr) throws SvException {
		Long id = 0L;
		DbDataArray dba = null;
		DbSearchExpression srchExpr = new DbSearchExpression();

		DbSearchCriterion filterByCodeValue = new DbSearchCriterion(VC.CODE_VALUE, DbCompareOperand.EQUAL,
				parentLabelValue);
		DbSearchCriterion filterByParentCodeValue = new DbSearchCriterion(VC.PARENT_CODE_VALUE,
				DbCompareOperand.ISNULL);

		srchExpr.addDbSearchItem(filterByCodeValue).addDbSearchItem(filterByParentCodeValue);
		dba = svr.getObjects(srchExpr, svCONST.OBJECT_TYPE_CODE, null, 0, 0);

		if (dba.size() == 1) {
			id = dba.get(0).getObjectId();
		} else {
			throw (new SvException("system.error.codelist_not_found", svCONST.systemUser, null, this));
		}

		return id;
	}

	/**
	 * Method that returns total cost per disaster claim
	 * 
	 * @param claim
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public BigDecimal getDisasterClaimTotalCost(DbDataObject claim, SvReader svr) throws SvException {
		BigDecimal total = new BigDecimal(0L);
		DbDataArray calculations = svr.getObjectsByParentId(claim.getObjectId(),
				SvReader.getTypeIdByName(VC.CLAIM_CALCULATION), null);
		if (!calculations.isEmpty()) {
			DbDataObject calc = calculations.get(0);
			if (!Objects.isNull(calc.getVal(VC.TOTAL_COST))) {
				total = new BigDecimal(calc.getVal(VC.TOTAL_COST).toString());
			}
		}
		return total;
	}

	/**
	 * Method that gets total damage or loss per disaster claim
	 * 
	 * @param claim
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public BigDecimal getDamageOrLossForClaim(DbDataObject claim, String damageOrLoss, SvReader svr)
			throws SvException {
		BigDecimal total = new BigDecimal(0L);
		DbDataArray calculations = svr.getObjectsByParentId(claim.getObjectId(),
				SvReader.getTypeIdByName(VC.CLAIM_CALCULATION), null);
		if (!calculations.isEmpty()) {
			DbDataObject calc = calculations.get(0);
			if (!Objects.isNull(calc.getVal(damageOrLoss))) {
				total = new BigDecimal(calc.getVal(damageOrLoss).toString());
			}
		}
		return total;
	}

	/**
	 * Method that gets the appropriate labelCode per category
	 * 
	 * @param fieldLabelCode
	 * @param subsector
	 * @param localeId
	 * @param svr
	 * @return
	 */
	public String checkTitleForJsonSchema(String fieldLabelCode, String subsector, String localeId, SvReader svr) {
		String translate = VC.EMPTY_STRING;
		String labelCodeWithSuffix = fieldLabelCode;
		String errMessage = VC.EMPTY_STRING;
		try {
			switch (subsector) {
			case VC.codeValue_11:
				labelCodeWithSuffix = labelCodeWithSuffix.concat("_11");
				break;
			case VC.codeValue_12:
				labelCodeWithSuffix = labelCodeWithSuffix.concat("_12");
				break;
			case VC.codeValue_21:
			case VC.codeValue_22:
				labelCodeWithSuffix = labelCodeWithSuffix.concat("_21");
				break;
			case VC.codeValue_31:
			case VC.codeValue_32:
				labelCodeWithSuffix = labelCodeWithSuffix.concat("_31");
				break;
			case VC.codeValue_41:
			case VC.codeValue_42:
				labelCodeWithSuffix = labelCodeWithSuffix.concat("_41");
				break;
			case VC.codeValue_51:
			case VC.codeValue_52:
				labelCodeWithSuffix = labelCodeWithSuffix.concat("_51");
				break;
			case VC.codeValue_61:
			case VC.codeValue_62:
			case VC.codeValue_63:
			case VC.codeValue_64:
				labelCodeWithSuffix = labelCodeWithSuffix.concat("_61");
				break;
			default:
				break;
			}
			translate = I18n.getText(localeId, labelCodeWithSuffix);
			if (translate.contains(VC.DOT)) {
				translate = I18n.getText(localeId, fieldLabelCode);
			}
		} catch (Exception ex) {
			log4j.error(errMessage);
		}
		return translate;
	}

	/**
	 * Method that returns coordinates for a given disaster
	 * 
	 * @param disaster
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public List<String> getLocationCoordinates(DbDataObject disaster, SvReader svr) throws SvException {
		Long locationObjId = Long.parseLong(disaster.getVal(VC.LOCATION_OBJ_ID).toString());
		String longitude = VC.EMPTY_STRING;
		String latitude = VC.EMPTY_STRING;
		List<String> coords = new ArrayList<>();
		DbDataObject location = new DbDataObject();
		location = svr.getObjectById(locationObjId, SvReader.getTypeIdByName(VC.LOCATION), null);
		if (location != null) {
			if (location.getVal(VC.LONGITUDE) != null) {
				longitude = location.getVal(VC.LONGITUDE).toString();
				coords.add(longitude);
			}
			if (location.getVal(VC.LATITUDE) != null) {
				latitude = location.getVal(VC.LATITUDE).toString();
				coords.add(latitude);
			}
		}
		return coords;
	}

	/**
	 * Methos that fills dynamic Json objects
	 * 
	 * @param objToBeFilled
	 * @param listOfJsonParams
	 */
	public void fillReactiveJson(JsonObject objToBeFilled, List<String> listOfJsonParams) {
		JsonObject reactive = new JsonObject();
		String current = VC.EMPTY_STRING;
		String innerTitle = VC.EMPTY_STRING;
		String innerType = VC.EMPTY_STRING;
		String labelCode = VC.EMPTY_STRING;
		JsonObject inner = new JsonObject();
		String[] parts = null;
		for (int i = 0; i < listOfJsonParams.size(); ++i) {
			current = listOfJsonParams.get(i);
			if (current.equals(VC.EMPTY_STRING)) {
				continue;
			}
			parts = current.split(VC.CUSTOM_SEPARATOR);
			innerTitle = parts[0];
			innerType = parts[1];
			labelCode = parts[2];

			inner = new JsonObject();
			inner.addProperty("type", innerType);
			inner.addProperty("title", innerTitle);
			reactive.add(labelCode, inner);
		}
		objToBeFilled.add("properties", reactive);
	}

	/**
	 * Method that gets all locations on higher level with coordinates
	 * 
	 * @param parentLocation
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public DbDataArray getChildLocations(DbDataObject parentLocation, SvReader svr) throws SvException {
		String parentLevel = parentLocation.getVal(VC.LEVEL).toString();
		String parentCode = parentLocation.getVal(VC.LEVEL + "_" + parentLevel).toString();
		String childLevel = String.valueOf(Integer.parseInt(parentLevel) + 1);
		String levelColumn = VC.LEVEL + "_" + childLevel;
		DbDataArray childLocations = new DbDataArray();
		DbSearchExpression srchExpr = new DbSearchExpression();
		DbSearchCriterion filterByCodeValue = new DbSearchCriterion(levelColumn, DbCompareOperand.LIKE,
				parentCode + VC.PERCENT_OPERATOR);
		DbSearchCriterion filterByLevel = new DbSearchCriterion(VC.LEVEL, DbCompareOperand.EQUAL, childLevel);
		srchExpr.addDbSearchItem(filterByCodeValue).addDbSearchItem(filterByLevel);
		DbDataArray searchResult = svr.getObjects(srchExpr, SvReader.getTypeIdByName(VC.LOCATION), null, 0, 0);
		for (DbDataObject childLocation : searchResult.getItems()) {
			if (childLocation.getVal(VC.LONGITUDE) != null) {
				childLocations.addDataItem(childLocation);
			}
		}
		return childLocations;
	}

	/**
	 * Method that checks if asset given org unit has associated asset claim
	 * 
	 * @param location
	 * @param disasterObjId
	 * @param claims
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public Boolean checkIfLocationHasClaims(DbDataObject location, DbDataArray claims, SvReader svr)
			throws SvException {
		DbDataArray assetClaims = new DbDataArray();
		for (DbDataObject claim : claims.getItems()) {
			assetClaims = svr.getObjectsByParentId(claim.getObjectId(), SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);
			for (DbDataObject assetClaim : assetClaims.getItems()) {
				DbDataObject assetLocation = svr.getObjectById(
						Long.parseLong(assetClaim.getVal(VC.LOCATION_OBJ_ID).toString()),
						SvReader.getTypeIdByName(VC.LOCATION), null);
				String orgUnitLocationLevel = location.getVal(VC.LEVEL).toString();
				if (assetLocation.getVal(VC.LEVEL_4).toString()
						.contains(location.getVal(VC.LEVEL + "_" + orgUnitLocationLevel).toString())) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * Method that creates SVAROG SYS PARAM if does not exist
	 * 
	 * @param paramName
	 * @param paramValue
	 * @param paramType
	 * @param svw        - SvWriter instance
	 * @param svr        - SvReader instance
	 * @return
	 * @throws SvException
	 */
	public void createSysParamIfNotExist(String paramName, String paramValue, String paramType, boolean shouldCommit,
			SvWriter svw, SvReader svr) throws SvException {
		if (!checkIfSysParamExists(paramName, svr)) {
			DbDataObject dboSysParam = createSysParam(paramName, paramValue, paramType);
			svw.saveObject(dboSysParam, shouldCommit);
		}
	}

	/**
	 * Method that checks if SVAROG SYS PARAM exist
	 * 
	 * @param paramName
	 * @param svr       - SvReader instance
	 * @return Boolean
	 */
	public Boolean checkIfSysParamExists(String paramNameValue, SvReader svr) {
		DbReader rdr = new DbReader();
		Boolean result = false;
		DbDataObject dbo = rdr.searchDbObjectBySingleFilter(svCONST.OBJECT_TYPE_SYS_PARAMS, VC.PARAM_NAME,
				paramNameValue, svr);
		if (dbo != null) {
			result = true;
		}
		return result;
	}

	/**
	 * Method that create/constructs SVAROG SYS PARAM according input params
	 * 
	 * @param paramName
	 * @param paramValue
	 * @param paramType
	 * @return DbDataObject
	 */
	public DbDataObject createSysParam(String paramName, String paramValue, String paramType) {
		DbDataObject dboSysParam = new DbDataObject();
		dboSysParam.setObjectType(svCONST.OBJECT_TYPE_SYS_PARAMS);
		dboSysParam.setVal(VC.PARAM_NAME, paramName);
		dboSysParam.setVal(VC.PARAM_VALUE, paramValue);
		dboSysParam.setVal(VC.PARAM_TYPE, paramType);
		return dboSysParam;
	}

	/**
	 * Method that checks if an SVAROG_ACL object exists in DB
	 * 
	 * @param objToSearchIn
	 * @param labelCode
	 * @param accessType
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public DbDataObject checkIfACLexists(Long objToSearchIn, String labelCode, String accessType, SvReader svr)
			throws SvException {
		DbDataObject result = null;
		DbDataArray results = null;
		DbSearchCriterion cr1 = new DbSearchCriterion(VC.LABEL_CODE, DbCompareOperand.EQUAL, labelCode);
		DbSearchCriterion cr2 = new DbSearchCriterion(VC.ACCESS_TYPE, DbCompareOperand.EQUAL, accessType);
		results = svr.getObjects(new DbSearchExpression().addDbSearchItem(cr1).addDbSearchItem(cr2), objToSearchIn,
				null, 0, 0);
		if (!results.isEmpty()) {
			result = results.get(0);
		}
		return result;
	}

	/**
	 * Method for Searching userGroup object in database
	 * 
	 * @param objToSearchIn
	 * @param groupType
	 * @param groupName
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public DbDataObject searchUserGroupInDb(Long objToSearchIn, String groupType, String groupName, SvReader svr)
			throws SvException {
		DbDataObject result = null;
		DbSearchCriterion cr1 = new DbSearchCriterion(VC.GROUP_TYPE, DbCompareOperand.EQUAL, groupType);
		DbSearchCriterion cr2 = new DbSearchCriterion(VC.GROUP_NAME, DbCompareOperand.EQUAL, groupName);
		DbSearchExpression dbse = new DbSearchExpression().addDbSearchItem(cr1).addDbSearchItem(cr2);
		DbDataArray results = svr.getObjects(dbse, objToSearchIn, null, 0, 0);
		if (!results.isEmpty()) {
			result = results.get(0);
		}
		return result;
	}

	/**
	 * Method that fetches all active disasters
	 * 
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public DbDataArray getValidDisasters(SvReader svr) throws SvException {
		DbDataArray dba = null;
		DbSearchExpression srchExpr = new DbSearchExpression();
		DbSearchCriterion crit1 = new DbSearchCriterion(VC.DATE_FROM, DbCompareOperand.LESS_EQUAL, new DateTime());
		DbSearchCriterion crit2 = new DbSearchCriterion(VC.DATE_TO, DbCompareOperand.GREATER_EQUAL, new DateTime());
		srchExpr.addDbSearchItem(crit1).addDbSearchItem(crit2);
		dba = svr.getObjects(srchExpr, SvReader.getTypeIdByName(VC.DISASTER), null, 0, 0);
		return dba;
	}

	/**
	 * Method that returns DbDataArray of ORG_UNITS linked per user
	 * 
	 * @param svr SvReader instance
	 * 
	 * @throws SvException
	 * @return DbDataObject
	 */
	public DbDataArray getAllOrgUnitsPerUser(SvReader svr) throws SvException {
		DbDataArray dboOrgUnitsPerUser = null;
		DbDataObject dboUser = SvReader.getUserBySession(svr.getSessionId());
		if (dboUser != null) {
			DbDataObject linkPoaUserOrgUnit = SvReader.getLinkType(VC.POA, svCONST.OBJECT_TYPE_USER,
					svCONST.OBJECT_TYPE_ORG_UNITS);
			dboOrgUnitsPerUser = svr.getObjectsByLinkedId(dboUser.getObjectId(), linkPoaUserOrgUnit, null, 0, 0);
		}
		return dboOrgUnitsPerUser;
	}

	/**
	 * Method that returns List of all ORG_UNIT names linked with the logged in user
	 * 
	 * @param svr SvReader instance
	 * 
	 * @throws SvException
	 * @return DbDataObject
	 */
	public List<String> getAllOrgUnitNamesPerUser(SvReader svr) throws SvException {
		List<String> orgUnitNames = new ArrayList<>();
		DbDataArray dboOrgUnitsPerUser = new DbDataArray();
		DbDataObject dboUser = SvReader.getUserBySession(svr.getSessionId());
		if (dboUser != null) {
			DbDataObject linkPoaUserOrgUnit = SvReader.getLinkType(VC.POA, svCONST.OBJECT_TYPE_USER,
					svCONST.OBJECT_TYPE_ORG_UNITS);
			dboOrgUnitsPerUser = svr.getObjectsByLinkedId(dboUser.getObjectId(), linkPoaUserOrgUnit, null, 0, 0);
		}
		if (svr.isAdmin() || dboOrgUnitsPerUser.isEmpty()) {
			orgUnitNames.add(VC.HEADQUARTER);
		} else {
			for (DbDataObject orgUnit : dboOrgUnitsPerUser.getItems()) {
				orgUnitNames.add(orgUnit.getVal(VC.NAME).toString());
			}
		}
		return orgUnitNames;
	}

	/**
	 * Method that returns all SVAROG_ORG_UNIT names linked with the specified user
	 * 
	 * @param dboUser
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public List<String> getAllOrgUnitNamesPerUserNoSkip(DbDataObject dboUser, SvReader svr) throws SvException {
		List<String> orgUnitNames = new ArrayList<>();
		DbDataArray dboOrgUnitsPerUser = new DbDataArray();
		Boolean proceed = true;
		UserManager um = new UserManager();
		if (um.checkIfAdmin(dboUser, svr)) {
			orgUnitNames.add(VC.HEADQUARTER);
			proceed = false;
		}
		if (proceed) {
			if (dboUser != null) {
				DbDataObject linkPoaUserOrgUnit = SvReader.getLinkType(VC.POA, svCONST.OBJECT_TYPE_USER,
						svCONST.OBJECT_TYPE_ORG_UNITS);
				dboOrgUnitsPerUser = svr.getObjectsByLinkedId(dboUser.getObjectId(), linkPoaUserOrgUnit, null, 0, 0);
			}
			for (DbDataObject orgUnit : dboOrgUnitsPerUser.getItems()) {
				orgUnitNames.add(orgUnit.getVal(VC.NAME).toString());
			}
		}
		return orgUnitNames;
	}

	public Boolean checkIfHasChangeForOneField(DbDataObject dbo1, DbDataObject dbo2, String fieldName) {
		Boolean result = false;
		if (dbo1.getVal(fieldName) != null && dbo2.getVal(fieldName) != null && Float
				.parseFloat(dbo1.getVal(fieldName).toString()) != Float.parseFloat(dbo2.getVal(fieldName).toString())) {
			result = true;
		}
		return result;
	}

	public Boolean checkIfHasChangeForMultipleFields(DbDataObject dbo1, DbDataObject dbo2,
			ArrayList<String> fieldNames) {
		Boolean result = false;
		for (String fieldName : fieldNames) {
			if (dbo1.getVal(fieldName) != null && dbo2.getVal(fieldName) != null
					&& Float.parseFloat(dbo1.getVal(fieldName).toString()) != Float
							.parseFloat(dbo2.getVal(fieldName).toString())) {
				result = true;
				break;
			}
		}
		return result;
	}

	/**
	 * Method that gets Link Object if Link exists
	 * 
	 * @param obj_1    Linked Object_Id 1
	 * @param obj_2    Linked Object_Id 2
	 * @param linkType Object type
	 * @param svr
	 * @return DbDataObject - SvLink Object
	 * @throws SvException
	 */
	public DbDataObject getLinkObject(Long obj_1, Long obj_2, Long linkType, SvReader svr) throws SvException {
		return getLinkObject(obj_1, obj_2, linkType, true, svr);
	}

	/**
	 * 
	 * 
	 * @param obj_1    - Linked Object_Id 1
	 * @param obj_2    - Linked Object_Id 2
	 * @param linkType - Object type
	 * @param useCache
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public DbDataObject getLinkObject(Long obj_1, Long obj_2, Long linkType, Boolean useCache, SvReader svr)
			throws SvException {
		DbDataObject getLink = null;
		DbDataArray resultArr;
		DbSearchCriterion cr1 = new DbSearchCriterion(VC.LINK_OBJ_ID_1, DbCompareOperand.EQUAL, obj_1);
		DbSearchCriterion cr2 = new DbSearchCriterion(VC.LINK_OBJ_ID_2, DbCompareOperand.EQUAL, obj_2);
		DbSearchCriterion cr3 = new DbSearchCriterion(VC.LINK_TYPE_ID, DbCompareOperand.EQUAL, linkType);
		DbSearchExpression dbse = new DbSearchExpression();
		dbse.addDbSearchItem(cr1).addDbSearchItem(cr2).addDbSearchItem(cr3);
		if (useCache) {
			resultArr = svr.getObjects(dbse, svCONST.OBJECT_TYPE_LINK, null, 0, 0);
		} else {
			resultArr = svr.getObjects(dbse, svCONST.OBJECT_TYPE_LINK, new DateTime(), 0, 0);
		}
		if (!resultArr.getItems().isEmpty()) {
			getLink = resultArr.get(0);
		}
		return getLink;
	}

	/**
	 * Wrapper method for findDataPerSingleFilter
	 * 
	 * @param columnName
	 * @param columnValue
	 * @param compareOperand
	 * @param objTypeId
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public DbDataArray findDataPerSingleFilter(String columnName, String columnValue, DbCompareOperand compareOperand,
			Long objTypeId, SvReader svr) throws SvException {
		return findDataPerSingleFilter(columnName, columnValue, compareOperand, objTypeId, 0, svr);
	}

	/**
	 * Wrapper method for findDataPerSingleFilter
	 * 
	 * @param columnName
	 * @param columnValue
	 * @param compareOperand
	 * @param objTypeId
	 * @param rowLimit
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public DbDataArray findDataPerSingleFilter(String columnName, String columnValue, DbCompareOperand compareOperand,
			Long objTypeId, Integer rowLimit, SvReader svr) throws SvException {
		return findDataPerSingleFilter(columnName, columnValue, compareOperand, objTypeId, rowLimit, null, svr);
	}

	/**
	 * Method that fetches data per single filter using several parameters
	 * 
	 * @param columnName
	 * @param columnValue
	 * @param compareOperand
	 * @param objTypeId
	 * @param rowLimit
	 * @param refDate
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public DbDataArray findDataPerSingleFilter(String columnName, String columnValue, DbCompareOperand compareOperand,
			Long objTypeId, Integer rowLimit, DateTime refDate, SvReader svr) throws SvException {
		DbDataArray result = null;
		DbSearchCriterion cr1 = null;
		if (compareOperand.equals(DbCompareOperand.LIKE)) {
			cr1 = new DbSearchCriterion(columnName, compareOperand, columnValue + VC.PERCENT_OPERATOR);
		} else if (compareOperand.equals(DbCompareOperand.ILIKE)) {
			cr1 = new DbSearchCriterion(columnName, compareOperand,
					VC.PERCENT_OPERATOR + columnValue + VC.PERCENT_OPERATOR);
		} else {
			cr1 = new DbSearchCriterion(columnName, compareOperand, columnValue);
		}
		result = svr.getObjects(new DbSearchExpression().addDbSearchItem(cr1), objTypeId, refDate, rowLimit, 0);
		return result;
	}

	/**
	 * Method that returns initial linked org unit and all sub org units linked to
	 * certain user
	 * 
	 * @param dboUser    User DbDataObject
	 * @param dboOrgUnit Selected/Initial Org Unit DbDataObject
	 * @param svr        SvReader instance
	 * @return
	 * @throws SvException
	 */
	public DbDataArray getAppropriateSubOrgUnits(DbDataObject dboUser, DbDataObject dboOrgUnit, SvReader svr)
			throws SvException {
		DbDataArray arrSubOrgUnits = new DbDataArray();
		if (dboOrgUnit.getVal(VC.NAME) != null) {
			DbDataObject dbLinkBetweenUserAndOrgUnit = SvReader.getLinkType(VC.POA, svCONST.OBJECT_TYPE_USER,
					svCONST.OBJECT_TYPE_ORG_UNITS);
			DbDataArray arrLinkedOrgUnitsPerUser = svr.getObjectsByLinkedId(dboUser.getObjectId(),
					dboUser.getObjectType(), dbLinkBetweenUserAndOrgUnit, svCONST.OBJECT_TYPE_ORG_UNITS, false,
					new DateTime(), 0, 0);
			if (!arrLinkedOrgUnitsPerUser.getItems().isEmpty()) {
				for (DbDataObject tempOrgUnit : arrLinkedOrgUnitsPerUser.getItems()) {
					if (tempOrgUnit.getVal(VC.NAME) != null
							&& tempOrgUnit.getAsString(VC.NAME).startsWith(dboOrgUnit.getAsString(VC.NAME))) {
						arrSubOrgUnits.addDataItem(tempOrgUnit);
					}
				}
			}
		} else if (dboOrgUnit.getVal(VC.NAME) != null && dboOrgUnit.getAsString(VC.NAME).equals(VC.HEADQUARTER)) {
			arrSubOrgUnits.addDataItem(dboOrgUnit);
		}
		return arrSubOrgUnits;
	}

	/**
	 * Method that finds the SVAROG_ORG_UNIT label text given the name
	 * 
	 * @param name
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public String findDboOrgUnitName(String name, SvReader svr) throws SvException {
		String parentCodeValue = VC.EMPTY_STRING;
		String locale = getLocaleId(svr);
		switch (name.length()) {
		case 4:
			parentCodeValue = VC.REGION;
			break;
		case 6:
			parentCodeValue = VC.MUNICIPALITY;
			break;
		case 8:
			parentCodeValue = VC.COMMUNITY;
			break;
		case 10:
			parentCodeValue = VC.VILLAGE;
			break;
		}
		String labelName = findLabelNameByCodeAndLocale(name, parentCodeValue, locale, svr);
		return labelName;
	}

	/**
	 * Method that builds separate search condition with one criteria
	 * 
	 * @param formVals
	 * @param dbse
	 * @param column
	 * @return
	 * @throws SvException
	 */
	public DbSearchExpression buildExpressionWithSingleCriterion(MultivaluedMap<String, String> formVals,
			DbSearchExpression dbse, String column) throws SvException {
		if (formVals.get(column) != null) {
			dbse = new DbSearchExpression();
			DbSearchCriterion dbCrit1 = null;
			String value = formVals.get(column).get(0).toString();
			if (column.equals(VC.LOCATION_OBJ_ID)) {
				dbCrit1 = new DbSearchCriterion(column, DbSearchCriterion.DbCompareOperand.EQUAL,
						Long.parseLong(value));
			} else {
				dbCrit1 = new DbSearchCriterion(column, DbSearchCriterion.DbCompareOperand.EQUAL, value);

			}
			dbse.addDbSearchItem(dbCrit1);
		}
		return dbse;
	}

	/**
	 * Method that builds separate search condition with the specified operand
	 * 
	 * @param formVals
	 * @param dbse
	 * @param column
	 * @param operand
	 * @return
	 * @throws SvException
	 */
	public DbSearchExpression buildExpressionWithSingleCriterion(MultivaluedMap<String, String> formVals,
			DbSearchExpression dbse, String column, DbSearchCriterion.DbCompareOperand operand) throws SvException {
		if (formVals.get(column) != null) {
			dbse = new DbSearchExpression();
			String value = formVals.get(column).get(0).toString();
			DbSearchCriterion dbCrit1 = new DbSearchCriterion(column, operand, value);
			dbse.addDbSearchItem(dbCrit1);
		}
		return dbse;
	}

	/**
	 * Method that filters inital data by org units assigned to the logged in user
	 * 
	 * @param svr
	 * @param data
	 * @return
	 * @throws SvException
	 */
	public DbDataArray filterDataByOrgUnits(SvReader svr, DbDataArray data) throws SvException {
		Long locationObjId = 0L;
		String level = VC.EMPTY_STRING;
		String levelColumn = VC.EMPTY_STRING;
		DbDataObject disasterClaimLocation = new DbDataObject();
		DbDataArray result = new DbDataArray();
		List<String> linkedOrgUnitNames = getAllOrgUnitNamesPerUser(svr);
		if (!linkedOrgUnitNames.contains(VC.HEADQUARTER)) {
			for (DbDataObject disasterClaim : data.getItems()) {
				locationObjId = Long.parseLong(disasterClaim.getVal(VC.LOCATION_OBJ_ID).toString());
				disasterClaimLocation = svr.getObjectById(locationObjId, SvReader.getTypeIdByName(VC.LOCATION), null);
				level = disasterClaimLocation.getVal(VC.LEVEL).toString();
				levelColumn = disasterClaimLocation.getVal(VC.LEVEL + "_" + level).toString();
				for (String unitName : linkedOrgUnitNames) {
					if (levelColumn.startsWith(unitName)) {
						result.addDataItem(disasterClaim);
						break;
					}
				}
			}
		} else {
			result = data;
		}
		return result;
	}

	/**
	 * Method that fetches disasters with given custom search filters
	 * 
	 * @param formVals
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public DbDataArray fetchDisastersWithMultipleFilters(MultivaluedMap<String, String> formVals, SvReader svr)
			throws SvException {
		DbDataArray fetchedDisasters = new DbDataArray();
		DbSearchExpression finalExpression = new DbSearchExpression();
		DbSearchExpression dbse = null;
		DbSearchExpression dbse1 = null;
		DbSearchExpression dbse2 = null;
		DbSearchExpression dbse3 = null;
		DbSearchExpression dbse4 = null;
		DbQueryObject query = null;
		dbse = buildExpressionWithSingleCriterion(formVals, dbse, VC.TYPE);
		if (dbse != null) {
			finalExpression.addDbSearchItem(dbse);
		}
		dbse1 = buildExpressionWithSingleCriterion(formVals, dbse1, VC.TYPE_CODELIST);
		if (dbse1 != null) {
			finalExpression.addDbSearchItem(dbse1);
		}
		dbse2 = buildExpressionWithSingleCriterion(formVals, dbse2, VC.NAME, DbSearchCriterion.DbCompareOperand.ILIKE);
		if (dbse2 != null) {
			finalExpression.addDbSearchItem(dbse2);
		}
		dbse3 = buildExpressionWithSingleCriterion(formVals, dbse3, VC.LOCATION_OBJ_ID);
		if (dbse3 != null) {
			finalExpression.addDbSearchItem(dbse3);
		}
		if (formVals.get(VC.DATE_FROM) != null) {
			dbse4 = new DbSearchExpression();
			DateTime dateFrom = DateTime.parse(formVals.get(VC.DATE_FROM).get(0).toString());
			DateTime dateTo = DateTime.parse(formVals.get(VC.DATE_TO).get(0).toString());
			DbSearchCriterion dbCrit1 = new DbSearchCriterion(VC.DATE_FROM,
					DbSearchCriterion.DbCompareOperand.GREATER_EQUAL, dateFrom);
			DbSearchCriterion dbCrit2 = new DbSearchCriterion(VC.DATE_TO, DbSearchCriterion.DbCompareOperand.LESS_EQUAL,
					dateTo);
			dbse4.addDbSearchItem(dbCrit1).addDbSearchItem(dbCrit2);
			finalExpression.addDbSearchItem(dbse4);
		}
		query = new DbQueryObject(SvReader.getDbtByName(VC.DISASTER), finalExpression, null, null);
		ArrayList<String> orderBy = new ArrayList<String>();
		orderBy.add(VC.PKID);
		query.setOrderByFields(orderBy);
		fetchedDisasters = svr.getObjects(query, 200, 0);
		return fetchedDisasters;
	}

	/**
	 * Method that fetches entities with given multiple custom search filters
	 * 
	 * @param formVals
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public DbDataArray fetchEntitiesWithMultipleFilters(MultivaluedMap<String, String> formVals, SvReader svr)
			throws SvException {
		DbDataArray fetchedEntites = new DbDataArray();
		DbSearchExpression finalExpression = new DbSearchExpression();
		DbSearchExpression dbse = null;
		DbSearchExpression dbse1 = null;
		DbSearchExpression dbse2 = null;
		DbSearchExpression dbse3 = null;
		DbSearchExpression dbse4 = null;
		DbQueryObject query = null;
		dbse = buildExpressionWithSingleCriterion(formVals, dbse, VC.ENTITY_NAME);
		if (dbse != null) {
			finalExpression.addDbSearchItem(dbse);
		}
		dbse1 = buildExpressionWithSingleCriterion(formVals, dbse1, VC.ENTITY_TYPE);
		if (dbse1 != null) {
			finalExpression.addDbSearchItem(dbse1);
		}
		dbse2 = buildExpressionWithSingleCriterion(formVals, dbse2, VC.IDENTITY_CODE);
		if (dbse2 != null) {
			finalExpression.addDbSearchItem(dbse2);
		}
		dbse3 = buildExpressionWithSingleCriterion(formVals, dbse3, VC.MOBILE);
		if (dbse3 != null) {
			finalExpression.addDbSearchItem(dbse3);
		}
		dbse4 = buildExpressionWithSingleCriterion(formVals, dbse4, VC.PHONE);
		if (dbse4 != null) {
			finalExpression.addDbSearchItem(dbse4);
		}
		query = new DbQueryObject(SvReader.getDbtByName(VC.ENTITY), finalExpression, null, null);
		ArrayList<String> orderBy = new ArrayList<String>();
		orderBy.add(VC.PKID);
		query.setOrderByFields(orderBy);
		fetchedEntites = svr.getObjects(query, 200, 0);
		return fetchedEntites;
	}

	/**
	 * Method that fetches disaster claims with multiple custom search requirements
	 * 
	 * @param formVals
	 * @param jrh
	 * @return
	 * @throws SvException
	 */
	public DbDataArray fetchDisasterClaimsWithMultipleFilters(MultivaluedMap<String, String> formVals, SvReader svr)
			throws SvException {
		DbDataArray fetchedDisasterClaims = new DbDataArray();
		DbSearchExpression dbse = null;
		DbSearchExpression dbse1 = null;
		DbSearchExpression dbse2 = null;
		DbSearchExpression dbse3 = null;
		DbSearchExpression finalExpression = new DbSearchExpression();
		DbSearchCriterion dbCrit1 = null;
		DbSearchCriterion temp = null;
		DbQueryObject query = null;
		String value = VC.EMPTY_STRING;
		if (formVals.get(VC.DISASTER_ID) != null || formVals.get(VC.DISASTER_OBJ_ID) != null) {
			dbse = new DbSearchExpression();
			if (formVals.get(VC.DISASTER_ID) != null) {
				value = formVals.get(VC.DISASTER_ID).get(0).toString();
			}
			if (formVals.get(VC.DISASTER_OBJ_ID) != null) {
				value = formVals.get(VC.DISASTER_OBJ_ID).get(0).toString();
			}
			if (!value.equals(VC.EMPTY_STRING)) {
				if (!value.contains(VC.COMMA)) {
					dbCrit1 = new DbSearchCriterion(VC.PARENT_ID, DbSearchCriterion.DbCompareOperand.EQUAL,
							Long.parseLong(value));
					dbse.addDbSearchItem(dbCrit1);
				} else {
					String[] parts = value.split(VC.COMMA);
					int length = parts.length;
					for (int i = 0; i < length; ++i) {
						temp = new DbSearchCriterion(VC.PARENT_ID, DbSearchCriterion.DbCompareOperand.EQUAL,
								Long.parseLong(parts[i]));
						if (i != length - 1) {
							temp.setNextCritOperand(DbLogicOperand.OR.toString());
						}
						dbse.addDbSearchItem(temp);
					}
				}
				finalExpression.addDbSearchItem(dbse);
			}
		}
		dbse1 = buildExpressionWithSingleCriterion(formVals, dbse1, VC.DISASTER_CLAIM_ID);
		if (dbse1 != null) {
			finalExpression.addDbSearchItem(dbse1);
		}
		dbse2 = buildExpressionWithSingleCriterion(formVals, dbse2, VC.STATUS);
		if (dbse2 != null) {
			finalExpression.addDbSearchItem(dbse2);
		}
		dbse3 = buildExpressionWithSingleCriterion(formVals, dbse3, VC.TARGET);
		if (dbse3 != null) {
			finalExpression.addDbSearchItem(dbse3);
		}
		query = new DbQueryObject(SvReader.getDbtByName(VC.DISASTER_CLAIM), finalExpression, null, null);
		ArrayList<String> orderBy = new ArrayList<String>();
		orderBy.add(VC.PKID);
		query.setOrderByFields(orderBy);
		fetchedDisasterClaims = svr.getObjects(query, 200, 0);
		return fetchedDisasterClaims;
	}

	/**
	 * Method that checks if the identity code length is appropriate
	 * 
	 * @param identityCode
	 * @param svr
	 */
	public static boolean checkIdentityCodeLength(String identityCode, SvReader svr) {
		boolean isProperLength = true;
		DbReader dbr = new DbReader();
		DbDataObject dboSysParam = dbr.searchDbObjectBySingleFilter(svCONST.OBJECT_TYPE_SYS_PARAMS, VC.PARAM_NAME,
				VC.PERSON_ID_LENGTH, svr);
		if (identityCode.length() != dboSysParam.getAsInt(VC.PARAM_VALUE)) {
			isProperLength = false;
		}
		return isProperLength;
	}

	/**
	 * Combine all location levels in a single key and fill JSON object
	 * 
	 * @param objId
	 * @param jObj
	 * @param locale
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public JsonObject getCustomLocationFormData(Long objId, JsonObject jObj, String locale, SvReader svr)
			throws SvException {
		DbDataObject location = svr.getObjectById(objId, SvReader.getTypeIdByName(VC.LOCATION), null);
		String levelColumn = VC.EMPTY_STRING;
		String terrUnitLabel = VC.EMPTY_STRING;
		List<String> terrUnits = Arrays.asList(VC.EMPTY_STRING, VC.STATE, VC.REGION, VC.MUNICIPALITY, VC.COMMUNITY,
				VC.VILLAGE);
		String fullLocation = VC.EMPTY_STRING;
		if (location != null) {
			String level = location.getAsString(VC.LEVEL);
			jObj.addProperty(VC.OBJECT_ID, location.getObjectId());
			jObj.addProperty(VC.STATUS, location.getStatus());
			jObj.addProperty(VC.LEVEL, level);
			if (location.getVal(VC.LONGITUDE) != null) {
				jObj.addProperty(VC.LONGITUDE, location.getAsString(VC.LONGITUDE));
			}
			if (location.getVal(VC.LATITUDE) != null) {
				jObj.addProperty(VC.LATITUDE, location.getAsString(VC.LATITUDE));
			}
			if (location.getVal(VC.EXTERNAL_ID) != null) {
				jObj.addProperty(VC.EXTERNAL_ID, location.getAsNumber(VC.EXTERNAL_ID));
			}
			for (Integer i = 1; i <= Integer.parseInt(level); ++i) {
				levelColumn = VC.LEVEL + "_" + i.toString();
				if (location.getVal(levelColumn) != null) {
					terrUnitLabel = findLabelNameByCodeAndLocale(location.getVal(levelColumn).toString(),
							terrUnits.get(i), locale, svr);
					fullLocation += terrUnitLabel + VC.COMMA;
				}
			}
			jObj.addProperty(VC.LOCATION, fullLocation.substring(0, fullLocation.length() - 1));
		}
		return jObj;
	}

	/**
	 * Get disasterClaims with disasterFilters
	 * 
	 * @param formVals
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public List<DbDataObject> combineFiltersDisaster(MultivaluedMap<String, String> formVals, SvReader svr)
			throws SvException {
		Long disasterId = 0L;
		String year = VC.EMPTY_STRING;
		Date dateFrom = null;
		Date dateTo = null;
		DbDataArray disasters = null;
		List<DbDataObject> disasterClaims = new ArrayList<>();
		List<DbDataObject> specificClaims = null;
		DbSearchExpression dbse = new DbSearchExpression();
		DbSearchCriterion dbc1 = null;
		DbSearchCriterion dbc2 = null;
		DbSearchCriterion dbc3 = null;
		DbSearchCriterion dbc4 = null;
		if (formVals.containsKey(VC.DISASTER_ID)) {
			disasterId = Long.parseLong(formVals.get(VC.DISASTER_ID).get(0).toString());
		}
		if (formVals.containsKey(VC.YEAR)) {
			year = formVals.get(VC.YEAR).get(0).toString();
		}
		if (formVals.containsKey(VC.DATE_FROM)) {
			dateFrom = Date.valueOf(formVals.get(VC.DATE_FROM).get(0).toString());
			dateTo = Date.valueOf(formVals.get(VC.DATE_TO).get(0).toString());
		}
		if (disasterId != 0L) {
			dbc1 = new DbSearchCriterion(VC.OBJECT_ID, DbCompareOperand.EQUAL, disasterId);
			dbse.addDbSearchItem(dbc1);
		}
		if (!year.equals(VC.EMPTY_STRING)) {
			dbc2 = new DbSearchCriterion(VC.YEAR, DbCompareOperand.EQUAL, year);
			dbse.addDbSearchItem(dbc2);
		}
		if (dateFrom != null) {
			dbc3 = new DbSearchCriterion(VC.DATE_FROM, DbCompareOperand.GREATER_EQUAL, dateFrom);
			dbc4 = new DbSearchCriterion(VC.DATE_TO, DbCompareOperand.LESS_EQUAL, dateTo);
			dbse.addDbSearchItem(dbc3).addDbSearchItem(dbc4);
		}
		if (dbc1 != null || dbc2 != null || dbc3 != null) {
			disasters = svr.getObjects(dbse, SvReader.getTypeIdByName(VC.DISASTER), null, 0, 0);
			if (disasters != null && !disasters.isEmpty()) {
				for (DbDataObject disaster : disasters.getItems()) {
					specificClaims = svr.getObjectsByParentId(disaster.getObjectId(),
							SvReader.getTypeIdByName(VC.DISASTER_CLAIM), null).getItems();
					if (specificClaims != null)
						disasterClaims.addAll(specificClaims);
				}
			}
		}
		return disasterClaims;
	}

	/**
	 * Get disaster claims with filters for ENTITY_ID and OBJECT_ID
	 * 
	 * @param formVals
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public List<DbDataObject> combineFiltersEntity(MultivaluedMap<String, String> formVals, SvReader svr)
			throws SvException {
		Long disasterClaimId = 0L;
		Long entityId = 0L;
		List<DbDataObject> disasterClaimsEntity = new ArrayList<DbDataObject>();
		List<DbDataObject> disasterClaims = new ArrayList<DbDataObject>();
		Boolean hasEntity = false;
		if (formVals.containsKey(VC.ENTITY_ID)) {
			hasEntity = true;
			entityId = Long.parseLong(formVals.get(VC.ENTITY_ID).get(0).toString());
			disasterClaimsEntity = svr
					.getObjectsByLinkedId(
							entityId, SvReader.getLinkType(VC.ENTITY_DISASTER_CLAIM,
									SvReader.getTypeIdByName(VC.ENTITY), SvReader.getTypeIdByName(VC.DISASTER_CLAIM)),
							null, null, null)
					.getItems();
			if (formVals.containsKey(VC.DISASTER_CLAIM_ID) && !disasterClaimsEntity.isEmpty()) {
				disasterClaimId = Long.parseLong(formVals.get(VC.DISASTER_CLAIM_ID).get(0).toString());
				for (DbDataObject disasterClaim : disasterClaimsEntity) {
					if (disasterClaim.getObjectId().equals(disasterClaimId)) {
						disasterClaims.add(disasterClaim);
					}
				}
			} else {
				disasterClaims.addAll(disasterClaimsEntity);
			}
		}
		if (!hasEntity && formVals.containsKey(VC.DISASTER_CLAIM_ID)) {
			disasterClaimId = Long.parseLong(formVals.get(VC.DISASTER_CLAIM_ID).get(0).toString());
			disasterClaims.add(svr.getObjectById(disasterClaimId, SvReader.getTypeIdByName(VC.DISASTER_CLAIM), null));
		}
		return disasterClaims;
	}

	/**
	 * Get all calculations with or without filters
	 * 
	 * @param locale
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public JsonArray generateCalculationObject(DbDataArray disasterClaims, String subsectorFilter, String locale,
			SvReader svr) throws SvException {
		JsonObject jObj = null;
		JsonArray jArr = new JsonArray();
		String disasterName = VC.EMPTY_STRING;
		String disasterType = VC.EMPTY_STRING;
		String disasterCode = VC.EMPTY_STRING;
		DbDataObject assetType = null;
		String subsector = VC.EMPTY_STRING;
		String translatedSubsector = VC.EMPTY_STRING;
		String category = VC.EMPTY_STRING;
		String type = VC.EMPTY_STRING;
		String additional = VC.EMPTY_STRING;
		String mapKey = VC.EMPTY_STRING;
		Map<String, String> calculationsBySubsector = null;
		DbDataObject disaster = null;
		DbDataObject claimCalc = null;
		DbDataArray assetClaims = null;
		DbDataArray claimCalcs = null;
		String costs = VC.EMPTY_STRING;
		String val = VC.EMPTY_STRING;
		String caseNumber = VC.EMPTY_STRING;
		String region = VC.EMPTY_STRING;
		String munic = VC.EMPTY_STRING;
		String commun = VC.EMPTY_STRING;
		String village = VC.EMPTY_STRING;
		DbDataObject location = null;
		if (disasterClaims != null && !disasterClaims.isEmpty()) {
			for (DbDataObject disasterClaim : disasterClaims.getItems()) {
				assetClaims = svr.getObjectsByParentId(disasterClaim.getObjectId(),
						SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);
				if (assetClaims != null && !assetClaims.isEmpty()) {
					calculationsBySubsector = new HashMap<String, String>();
					location = svr.getObjectById(disasterClaim.getAsLong(VC.LOCATION_OBJ_ID),
							SvReader.getTypeIdByName(VC.LOCATION), null);
					disaster = svr.getObjectById(disasterClaim.getParentId(), SvReader.getTypeIdByName(VC.DISASTER),
							null);
					disasterName = disaster.getAsString(VC.NAME);
					disasterType = findLabelNameByCodeAndLocale(disaster.getAsString(VC.TYPE), VC.DISASTER_MAINCLASS,
							locale, svr);
					disasterCode = disaster.getVal(VC.DISASTER_CODE).toString();
					caseNumber = disasterClaim.getAsString(VC.DISASTER_CLAIM_ID);
					if (location.getVal(VC.LEVEL_2) != null) {
						region = findLabelNameByCodeAndLocale(location.getVal(VC.LEVEL_2).toString(), VC.REGION, locale,
								svr);
					}
					if (location.getVal(VC.LEVEL_3) != null) {
						munic = findLabelNameByCodeAndLocale(location.getVal(VC.LEVEL_3).toString(), VC.MUNICIPALITY,
								locale, svr);
					}
					if (location.getVal(VC.LEVEL_4) != null) {
						commun = findLabelNameByCodeAndLocale(location.getVal(VC.LEVEL_4).toString(), VC.COMMUNITY,
								locale, svr);
					}
					if (location.getVal(VC.LEVEL_5) != null) {
						village = findLabelNameByCodeAndLocale(location.getVal(VC.LEVEL_5).toString(), VC.VILLAGE,
								locale, svr);
					}
					for (DbDataObject assetClaim : assetClaims.getItems()) {
						claimCalcs = svr.getObjectsByParentId(assetClaim.getObjectId(),
								SvReader.getTypeIdByName(VC.CLAIM_CALCULATION), null);
						if (claimCalcs != null && !claimCalcs.isEmpty()) {
							claimCalc = claimCalcs.get(0);
							assetType = svr.getObjectById(assetClaim.getAsLong(VC.ASSET_TYPE_ID),
									SvReader.getTypeIdByName(VC.ASSET_TYPE), null);
							subsector = assetType.getAsString(VC.SUBSECTOR);
							if (subsectorFilter.equals(VC.EMPTY_STRING) || subsectorFilter.equals(subsector)) {
								mapKey = subsector + "#";
								if (assetType.getVal(VC.CATEGORY) != null)
									mapKey += assetType.getAsString(VC.CATEGORY) + "#";
								if (assetType.getVal(VC.type) != null)
									mapKey += assetType.getAsString(VC.type) + "#";
								if (assetType.getVal(VC.ADDITIONAL) != null)
									mapKey += assetType.getAsString(VC.ADDITIONAL);
								if (calculationsBySubsector.containsKey(mapKey)) {
									val = calculationsBySubsector.get(mapKey);
									String[] parts = val.split("#");
									BigDecimal currentDamage = new BigDecimal(parts[0]);
									BigDecimal currentLoss = new BigDecimal(parts[1]);
									BigDecimal newDamage = currentDamage
											.add(new BigDecimal(claimCalc.getAsString(VC.DAMAGE)));
									BigDecimal newLoss = currentLoss
											.add(new BigDecimal(claimCalc.getAsString(VC.LOSS)));
									BigDecimal newTotalCost = newDamage.add(newLoss);
									costs = newDamage.toString() + "#" + newLoss.toString() + "#"
											+ newTotalCost.toString();
									calculationsBySubsector.put(mapKey, costs);
								} else {
									costs = claimCalc.getAsString(VC.DAMAGE) + "#";
									costs += claimCalc.getAsString(VC.LOSS) + "#";
									costs += claimCalc.getAsString(VC.TOTAL_COST);
									calculationsBySubsector.put(mapKey, costs);
								}
							}
						}
					}
					for (Entry<String, String> entry : calculationsBySubsector.entrySet()) {
						jObj = new JsonObject();
						jObj.addProperty(VC.DISASTER_NAME, disasterName);
						jObj.addProperty(VC.DISASTER_TYPE, disasterType);
						jObj.addProperty(VC.DISASTER_CODE, disasterCode);
						jObj.addProperty(VC.DISASTER_CLAIM_ID, caseNumber);
						jObj.addProperty(VC.REGION, region);
						jObj.addProperty(VC.MUNICIPALITY, munic);
						jObj.addProperty(VC.COMMUNITY, commun);
						jObj.addProperty(VC.VILLAGE, village);
						String[] parts = entry.getKey().split("#");
						translatedSubsector = findLabelNameByCodeAndLocale(parts[0], VC.SUBSECTOR_CODELIST, locale,
								svr);
						jObj.addProperty(VC.SUBSECTOR, translatedSubsector);
						if (parts.length > 1) {
							category = findLabelNameByCodeAndLocale(parts[1], VC.SUBSECTOR_CATEGORY, locale, svr);
							jObj.addProperty(VC.CATEGORY, category);
						}
						if (parts.length > 2) {
							type = findLabelNameByCodeAndLocale(parts[2], VC.ASSET_TYPE_TYPE, locale, svr);
							jObj.addProperty(VC.TYPE, type);
						}
						if (parts.length > 3) {
							additional = findLabelNameByCodeAndLocale(parts[3], VC.ASSET_TYPE_ADDITIONAL, locale, svr);
							jObj.addProperty(VC.ADDITIONAL, additional);
						}
						parts = entry.getValue().split("#");
						jObj.addProperty(VC.TOTAL_DAMAGE, parts[0]);
						jObj.addProperty(VC.TOTAL_LOSS, parts[1]);
						jObj.addProperty(VC.TOTAL_COST, parts[2]);
						jArr.add(jObj);
					}
				}
			}
		}
		return jArr;
	}
}