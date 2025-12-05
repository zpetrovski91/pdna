package com.prtech.pdna;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Properties;

import javax.ws.rs.core.MultivaluedMap;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.prtech.svarog.I18n;
import com.prtech.svarog.SvException;
import com.prtech.svarog.SvReader;
import com.prtech.svarog.SvWriter;
import com.prtech.svarog.svCONST;
import com.prtech.svarog_common.DbDataArray;
import com.prtech.svarog_common.DbDataObject;
import com.prtech.svarog_common.DbSearchCriterion;
import com.prtech.svarog_common.DbSearchCriterion.DbCompareOperand;
import com.prtech.svarog_common.DbSearchExpression;

/**
 * Class that contains reusable helper methods for WsPdna
 * 
 *
 */
public class HelperMethods {
	static final Logger log4j = LogManager.getLogger(HelperMethods.class.getName());

	/**
	 * Method that creates a dynamic JSON objects for given list of indicators
	 * 
	 * @param indicators
	 * @return
	 */
	public JsonObject createIndicatorsJsonObject(List<String> indicators) {
		JsonObject result = new JsonObject();
		int position = 0;
		for (String indicator : indicators) {
			String[] parts = indicator.split("#");
			String value = parts[0];
			String code = parts[1];
			result.addProperty("ind_" + position + "_" + code, new BigDecimal(value));
			++position;
		}
		return result;
	}

	/**
	 * Method that return indicator codes per subsector
	 * 
	 * @param subsector
	 * @return
	 */
	public List<String> getIndicatorCodesList(String subsector) {
		List<String> indicatorCodes = new ArrayList<>();
		for (int i = 1; i < 25; ++i) {
			indicatorCodes.add(String.valueOf(i));
		}
		indicatorCodes.remove(VC.codeValue_3);
		switch (subsector) {
		case VC.FORESTRY:
			indicatorCodes.remove(VC.codeValue_5);
			indicatorCodes.remove(VC.codeValue_6);
			indicatorCodes.remove(VC.codeValue_7);
			indicatorCodes.remove(VC.codeValue_8);
			indicatorCodes.remove(VC.codeValue_9);
			indicatorCodes.remove(VC.codeValue_20);
			indicatorCodes.remove(VC.codeValue_21);
			break;
		case VC.ANNUAL:
			indicatorCodes.remove(VC.codeValue_6);
			indicatorCodes.remove(VC.codeValue_9);
			break;
		case VC.ITEMS:
			indicatorCodes.remove(VC.codeValue_10);
			indicatorCodes.remove(VC.codeValue_12);
			indicatorCodes.remove(VC.codeValue_13);
			indicatorCodes.remove(VC.codeValue_14);
			indicatorCodes.remove(VC.codeValue_15);
			indicatorCodes.remove(VC.codeValue_17);
			indicatorCodes.remove(VC.codeValue_18);
			indicatorCodes.remove(VC.codeValue_19);
			break;
		}
		return indicatorCodes;
	}

	/**
	 * Method that converts timestamp to date for printing
	 * 
	 * @param timestamp
	 * @return
	 */
	public String convertTimeStampToDate(String timestamp) {
		String[] splitted = timestamp.split(VC.PLUS_SEPARATOR);
		splitted = splitted[0].split("T");
		String part1 = splitted[0];
		String part2 = splitted[1].split(VC.DOT_SEPARATOR)[0];
		return part1 + " " + part2;
	}

	/**
	 * Method that converts the map of dates and calc numbers to Json
	 * 
	 * @param pairs
	 * @return
	 */
	public JsonArray convertAllPairsToJson(Map<String, Long> pairs) {
		JsonArray jArray = new JsonArray();
		JsonObject result = null;
		for (Entry<String, Long> entry : pairs.entrySet()) {
			result = new JsonObject();
			String key = convertTimeStampToDate(entry.getKey());
			Long value = entry.getValue();
			result.addProperty("date", key);
			result.addProperty("calc_number", value);
			jArray.add(result);
		}
		return jArray;
	}

	/**
	 * Helper method for editing the desired field properties
	 * 
	 * @param tableName - the name of the table of the field
	 * @param fieldName - the name of the desired field which properties would be
	 *                  set
	 * @param value     - the value to be added for the field property
	 * @param action    - the property name of the desired field to be edited
	 * @param svr       - SvCore instance
	 * @param svw       - SvCore instance
	 * @throws SvException
	 */
	public void editFieldProperties(String tableName, String fieldName, long value, String action, SvReader svr,
			SvWriter svw, boolean shouldCommit) throws SvException {
		DbDataObject field = null;
		DbDataObject table = SvReader.getDbtByName(tableName.toUpperCase());

		if (table == null) {
			throw new SvException("ERROR table named " + tableName + " is not found! ", svr.getInstanceUser());
		}
		DbSearchExpression dbse = new DbSearchExpression();
		DbSearchCriterion dbsc1 = new DbSearchCriterion(VC.PARENT_ID, DbCompareOperand.EQUAL, table.getObjectId());
		DbSearchCriterion dbsc2 = new DbSearchCriterion(VC.FIELD_NAME, DbCompareOperand.EQUAL, fieldName.toUpperCase());
		dbse.addDbSearchItem(dbsc1);
		dbse.addDbSearchItem(dbsc2);
		DbDataArray fields = svr.getObjects(dbse, SvReader.getTypeIdByName(VC.SVAROG_FIELDS), null, 0, 0);
		if (fields != null && !fields.isEmpty()) {
			field = fields.get(0);
		} else {
			throw new SvException("ERROR field named " + fieldName + " is not found! ", svr.getInstanceUser());
		}
		field.setVal(action, value);
		if (field.getIsDirty()) {
			svw.saveObject(field, shouldCommit);
		}
		log4j.info("Object SVAROG_FIELDS: " + fieldName + " updated with new " + action);
	}

	/**
	 * Method that returns the formulas per ASSET_CLAIM in JSON Array
	 * 
	 * @param jArray
	 * @param assetClaims
	 * @param svr
	 * @throws SvException
	 */
	public JsonArray getFormulasForItems(DbDataArray assetClaims, SvReader svr) throws SvException {
		JsonObject jObj = new JsonObject();
		JsonArray jArray = new JsonArray();
		String category = VC.EMPTY_STRING;
		String damage = VC.EMPTY_STRING;
		String loss = VC.EMPTY_STRING;
		DbDataObject assetType = null;
		DbDataObject cldBasic = null;
		DbDataObject additionalCld = null;
		DbDataArray additional_clds = null;
		String additionalTableName = VC.EMPTY_STRING;
		DbReader dbr = new DbReader();
		String locale = dbr.getLocaleId(svr);
		for (DbDataObject assetClaim : assetClaims.getItems()) {
			jObj = new JsonObject();
			jObj.addProperty(VC.ASSET_CLAIM_ID, assetClaim.getObjectId());
			assetType = svr.getObjectById((Long) assetClaim.getVal(VC.ASSET_TYPE_ID),
					SvReader.getTypeIdByName(VC.ASSET_TYPE), null);
			category = assetType.getVal(VC.CATEGORY).toString();
			switch (category) {
			case VC.codeValue_11:
				loss = "( " + I18n.getText(locale, "cld_basic.c_destroyed_units_11") + " * "
						+ I18n.getText(locale, "cld_basic.std_income_per_unit_11") + " )" + " + " + "( "
						+ I18n.getText(locale, "cld_basic.c_damaged_units_11") + " * "
						+ I18n.getText(locale, "cld_basic.yield_reduction_11") + " * "
						+ I18n.getText(locale, "cld_basic.std_income_per_unit_11") + " )" + " + " + "( "
						+ I18n.getText(locale, "cld_basic.c_damaged_units_11") + " * "
						+ I18n.getText(locale, "cld_basic.recovery_cost") + " )";
				cldBasic = svr.getObjectById((Long) assetClaim.getVal(VC.CLD_OBJECT_ID),
						SvReader.getTypeIdByName(VC.CLD_BASIC), null);
				if (cldBasic != null) {
					additionalTableName = dbr.findAdditionalTableName(assetType.getVal(VC.CATEGORY).toString(), svr);
					if (additionalTableName != VC.EMPTY_STRING) {
						additional_clds = svr.getObjectsByParentId(cldBasic.getObjectId(),
								SvReader.getTypeIdByName(additionalTableName), null);
						if (!additional_clds.getItems().isEmpty()) {
							additionalCld = additional_clds.get(0);
							if ((boolean) additionalCld.getVal(VC.IS_REPLANT_POSSIBLE)) {
								loss += " + " + "( ( " + I18n.getText(locale, "cld_basic.c_destroyed_units_11") + " * "
										+ I18n.getText(locale, "cld_basic.replacement_cost_11") + " )" + " - " + "( "
										+ I18n.getText(locale, "cld_basic.return_revenue_11") + " * "
										+ I18n.getText(locale, "cld_basic.c_destroyed_units_11") + " ) )";
							}
						}
					}
				}
				jObj.addProperty(VC.LOSS, loss);
				break;
			case VC.codeValue_12:
				damage = "( " + I18n.getText(locale, "cld_basic.c_destroyed_units_12") + " * "
						+ I18n.getText(locale, "cld_basic.replacement_cost_12") + " - "
						+ I18n.getText(locale, "cld_basic.return_revenue_12") + " )";
				loss = "( " + I18n.getText(locale, "cld_basic.c_damaged_units_12") + " * "
						+ I18n.getText(locale, "cld_crops_perennial.yrs_until_recover") + " * "
						+ I18n.getText(locale, "cld_basic.yield_reduction_12") + " * "
						+ I18n.getText(locale, "cld_basic.std_income_per_unit_12") + " ) " + " + " + "( "
						+ I18n.getText(locale, "cld_basic.c_destroyed_units_12") + " * "
						+ I18n.getText(locale, "cld_crops_perennial.yrs_until_productive") + " * "
						+ I18n.getText(locale, "cld_basic.std_income_per_unit_12") + " )" + " + " + "( "
						+ I18n.getText(locale, "cld_basic.c_damaged_units_12") + " * "
						+ I18n.getText(locale, "cld_crops_perennial.yrs_until_recover") + " * "
						+ I18n.getText(locale, "cld_basic.recovery_cost_51") + " )";
				jObj.addProperty(VC.DAMAGE, damage);
				jObj.addProperty(VC.LOSS, loss);
				break;
			case VC.codeValue_21:
				damage = "( " + I18n.getText(locale, "cld_basic.c_destroyed_units_21") + " * "
						+ I18n.getText(locale, "cld_basic.replacement_cost_21") + " - "
						+ I18n.getText(locale, "cld_basic.return_revenue_21") + " )";
				loss = "( " + I18n.getText(locale, "cld_basic.c_damaged_units_21") + " * "
						+ I18n.getText(locale, "cld_basic.yield_reduction_21") + " * "
						+ I18n.getText(locale, "cld_basic.std_income_per_unit_21") + " )" + " + " + " ( "
						+ I18n.getText(locale, "cld_basic.c_destroyed_units_21") + " * "
						+ I18n.getText(locale, "cld_basic.std_income_per_unit_21") + " ) " + " + " + " ( "
						+ I18n.getText(locale, "cld_basic.c_damaged_units_21") + " * "
						+ I18n.getText(locale, "cld_basic.recovery_cost_21") + " ) ";
				jObj.addProperty(VC.DAMAGE, damage);
				jObj.addProperty(VC.LOSS, loss);
				break;
			case VC.codeValue_31:
				String assetTypeType = assetType.getVal(VC.TYPE).toString();
				switch (assetTypeType) {
				case VC.codeValue_313:
				case VC.codeValue_314:
					damage = "( " + I18n.getText(locale, "cld_basic.destroyed_units") + " * "
							+ I18n.getText(locale, "cld_basic.replacement_cost_31") + " )";
					jObj.addProperty(VC.DAMAGE, damage);
					break;
				case VC.codeValue_311:
				case VC.codeValue_312:
					loss = "( " + I18n.getText(locale, "cld_basic.c_damaged_units_31") + " * "
							+ I18n.getText(locale, "cld_basic.yield_reduction_31") + " * "
							+ I18n.getText(locale, "cld_basic.std_income_per_unit_31") + " )" + " + " + "( "
							+ I18n.getText(locale, "cld_basic.damaged_units") + " * "
							+ I18n.getText(locale, "cld_basic.recovery_cost_31") + " )";
					jObj.addProperty(VC.LOSS, loss);
					break;
				}
				break;
			case VC.codeValue_51:
				loss = "( " + I18n.getText(locale, "cld_forestry.affected_area") + " * "
						+ I18n.getText(locale, "cld_forestry.decrease_share") + " * "
						+ I18n.getText(locale, "cld_forestry.years_of_reduction") + " * "
						+ I18n.getText(locale, "cld_forestry.harvest_value") + " ) " + " + " + "( "
						+ I18n.getText(locale, "cld_forestry.affected_area") + " * "
						+ I18n.getText(locale, "cld_forestry.decrease_share") + " * "
						+ I18n.getText(locale, "cld_forestry.replanting_index") + " * "
						+ I18n.getText(locale, "cld_forestry.replanting_index_cost") + " )";
				jObj.addProperty(VC.LOSS, loss);
				break;
			case VC.codeValue_52:
				loss = "( " + I18n.getText(locale, "cld_basic.replacement_cost") + " * "
						+ I18n.getText(locale, "cld_basic.damaged_units_61") + " )";
				jObj.addProperty(VC.LOSS, loss);
				break;
			case VC.codeValue_32:
			case VC.codeValue_22:
			case VC.codeValue_13:
			case VC.codeValue_61:
			case VC.codeValue_62:
			case VC.codeValue_63:
			case VC.codeValue_64:
				damage = "( " + I18n.getText(locale, "cld_basic.replacement_cost") + " * "
						+ I18n.getText(locale, "cld_basic.c_destroyed_units") + " )" + " + " + "( "
						+ I18n.getText(locale, "cld_basic.c_damaged_units_61") + " * "
						+ I18n.getText(locale, "cld_items.repair_cost") + " )";
				jObj.addProperty(VC.DAMAGE, damage);
				break;
			}
			jArray.add(jObj);
		}
		return jArray;
	}

	/**
	 * Method that checks if arrUserGroups contains pdna_administrators as userGroup
	 * 
	 * @param arrUserGroups
	 * @return
	 */
	public Boolean checkIfUserBelongsToPdnaAdministratorsUserGroup(DbDataArray arrUserGroups) {
		Boolean res = false;
		for (DbDataObject userGroup : arrUserGroups.getItems()) {
			if (userGroup.getVal(VC.GROUP_NAME) != null
					&& userGroup.getVal(VC.GROUP_NAME).equals(VC.PDNA_ADMINISTRATORS)) {
				res = true;
				break;
			}
		}
		return res;
	}

	/**
	 * Method that fills the Properties object by report name
	 * 
	 * @param prop
	 * @param reportName
	 * @param formVals
	 */
	public void fillProperiesPerReportName(Properties prop, String reportName,
			MultivaluedMap<String, String> formVals) {
		String localeCode = VC.en_US;
		if (formVals.get(VC.LOCALE_CODE) != null) {
			localeCode = formVals.get(VC.LOCALE_CODE).get(0).toString();
		}
		prop.put(VC.locale_code, localeCode);
		switch (reportName) {
		case VC.sendai_wrapper:
		case VC.sendai_revised_main:
		case VC.sendai_all_perspectives:
		case VC.sendai_main_hazard:
		case VC.sendai_main_geography:
			String year = VC.EMPTY_STRING;
			String disaster_obj_id = VC.EMPTY_STRING;
			String location_obj_id = VC.EMPTY_STRING;
			if (formVals.get(VC.YEAR) != null) {
				year = formVals.get(VC.YEAR).get(0).toString();
			}
			if (formVals.get(VC.DISASTER_OBJ_ID) != null) {
				disaster_obj_id = formVals.get(VC.DISASTER_OBJ_ID).get(0).toString();
			}
			if (formVals.get(VC.LOCATION_OBJ_ID) != null) {
				location_obj_id = formVals.get(VC.LOCATION_OBJ_ID).get(0).toString();
			}
			prop.put(VC.year, year);
			prop.put(VC.disaster_obj_id, disaster_obj_id);
			prop.put(VC.location_obj_id, location_obj_id);
			break;
		case VC.entity_report_main:
			String entity_type = VC.EMPTY_STRING;
			if (formVals.get(VC.ENTITY_TYPE) != null) {
				entity_type = formVals.get(VC.ENTITY_TYPE).get(0).toString();
			}
			prop.put(VC.entitytype, entity_type);
			break;
		}
	}

	/**
	 * Fill JSON object with cumulative values
	 * 
	 * @param jArray
	 * @param locale
	 * @param labelCode
	 * @param dlCummulative
	 * @param svr
	 */
	public void fillJSonObjectWithCumulativeData(JsonArray jArray, String locale, String labelCode,
			DbDataObject dlCummulative, SvReader svr) {
		JsonObject jObj = new JsonObject();
		String damage = VC.EMPTY_STRING;
		String loss = VC.EMPTY_STRING;
		switch (labelCode) {
		case "asset_type.subsector.crop":
			damage = dlCummulative.getVal(VC.CROPS_D).toString();
			loss = dlCummulative.getVal(VC.CROPS_L).toString();
			break;
		case "asset_type.subsector.livestock":
			damage = dlCummulative.getVal(VC.LIVESTOCK_D).toString();
			loss = dlCummulative.getVal(VC.LIVESTOCK_D).toString();
			break;
		case "asset_type.subsector.aquaculture":
			damage = dlCummulative.getVal(VC.AQUACULTURE_D).toString();
			loss = dlCummulative.getVal(VC.AQUACULTURE_L).toString();
			break;
		case "asset_type.subsector.forestry":
			damage = dlCummulative.getVal(VC.FORESTRY_D).toString();
			loss = dlCummulative.getVal(VC.FORESTRY_L).toString();
			break;
		case "asset_type.subsector.items":
			damage = dlCummulative.getVal(VC.ITEMS_D).toString();
			loss = dlCummulative.getVal(VC.ITEMS_L).toString();
			break;
		}
		jObj.addProperty(VC.SUBSECTOR, I18n.getText(locale, labelCode));
		jObj.addProperty(VC.TOTAL_DAMAGE, damage);
		jObj.addProperty(VC.TOTAL_LOSS, loss);
		jArray.add(jObj);
	}

	/**
	 * Get damage and loss cumulative calculations
	 * 
	 * @param disasterClaimObjId
	 * @param locale
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public JsonArray getDLCummulativeCalculations(Long disasterClaimObjId, String locale, SvReader svr)
			throws SvException {
		JsonArray jArray = new JsonArray();
		JsonObject total = new JsonObject();
		DbDataObject disasterClaim = svr.getObjectById(disasterClaimObjId, SvReader.getTypeIdByName(VC.DISASTER_CLAIM),
				null);
		DbDataArray dlCummulatives = svr.getObjectsByParentId(disasterClaim.getParentId(),
				SvReader.getTypeIdByName(VC.DL_CUMULATIVE), null);
		DbDataObject dlCummulative = null;
		if (dlCummulatives != null && !dlCummulatives.isEmpty()) {
			dlCummulative = dlCummulatives.get(0);
			fillJSonObjectWithCumulativeData(jArray, locale, "asset_type.subsector.crop", dlCummulative, svr);
			fillJSonObjectWithCumulativeData(jArray, locale, "asset_type.subsector.livestock", dlCummulative, svr);
			fillJSonObjectWithCumulativeData(jArray, locale, "asset_type.subsector.aquaculture", dlCummulative, svr);
			fillJSonObjectWithCumulativeData(jArray, locale, "asset_type.subsector.forestry", dlCummulative, svr);
			fillJSonObjectWithCumulativeData(jArray, locale, "asset_type.subsector.items", dlCummulative, svr);
		}
		if (dlCummulative != null) {
			total.addProperty("TOTAL_DAMAGE_ALL", dlCummulative.getVal(VC.TOTAL_DAMAGE).toString());
			total.addProperty("TOTAL_LOSS_ALL", dlCummulative.getVal(VC.TOTAL_LOSS).toString());
			jArray.add(total);
		}
		return jArray;
	}

	/**
	 * Method that gets the column value of a given DbDataObject
	 * 
	 * @param dbo
	 * @param columnName
	 * @return
	 * @throws SvException
	 */
	public String checkIfFieldExistsAndFillJsonWithValue(DbDataObject dbo, String tableName, String columnName,
			JsonObject jObj, SvReader svr) throws SvException {
		String ret = VC.EMPTY_STRING;
		if (dbo.getVal(columnName) != null) {
			ret = dbo.getVal(columnName).toString();
			jObj.addProperty(tableName + "." + columnName.toUpperCase(), ret);
		}
		return ret;
	}

	/**
	 * Method that fills JSON array with general data for disaster claims
	 * 
	 * @param disasterClaims
	 * @param jArray
	 * @throws SvException
	 */
	public void fillDisasterClaimJsonWithGenericValues(DbDataArray disasterClaims, JsonArray jArray, DbReader dbr,
			String locale, SvReader svr) throws SvException {
		JsonObject jObj = null;
		String fullLocation = VC.EMPTY_STRING;
		for (DbDataObject disasterClaim : disasterClaims.getItems()) {
			jObj = new JsonObject();
			jObj.addProperty(VC.DISASTER_CLAIM + VC.DOT + VC.PARENT_ID, disasterClaim.getParentId());
			jObj.addProperty(VC.DISASTER_CLAIM + VC.DOT + VC.OBJECT_ID, disasterClaim.getObjectId());
			jObj.addProperty(VC.DISASTER_CLAIM + VC.DOT + VC.OBJECT_TYPE, disasterClaim.getObjectType());
			jObj.addProperty(VC.DISASTER_CLAIM + VC.DOT + VC.STATUS, disasterClaim.getStatus());
			fullLocation = dbr.findLocationFullNameWithLocale((Long) disasterClaim.getVal(VC.LOCATION_OBJ_ID), locale,
					svr);
			checkIfFieldExistsAndFillJsonWithValue(disasterClaim, VC.DISASTER_CLAIM, VC.DISASTER_CLAIM_ID, jObj, svr);
			jObj.addProperty(VC.DISASTER_CLAIM + VC.DOT + VC.LOCATION, fullLocation);
			checkIfFieldExistsAndFillJsonWithValue(disasterClaim, VC.DISASTER_CLAIM, VC.DISASTER_NAME, jObj, svr);
			checkIfFieldExistsAndFillJsonWithValue(disasterClaim, VC.DISASTER_CLAIM, VC.DT_RECEIVED, jObj, svr);
			checkIfFieldExistsAndFillJsonWithValue(disasterClaim, VC.DISASTER_CLAIM, VC.LOCATION_OBJ_ID, jObj, svr);
			checkIfFieldExistsAndFillJsonWithValue(disasterClaim, VC.DISASTER_CLAIM, VC.TARGET, jObj, svr);
			jArray.add(jObj);
		}
	}

	/**
	 * Method that fills JSON array with generic disaster data
	 * 
	 * @param disasters
	 * @param jArray
	 * @throws SvException
	 */
	public void fillDisasterJsonWithGenericValues(DbDataArray disasters, JsonArray jArray, DbReader dbr, String locale,
			SvReader svr) throws SvException {
		JsonObject jObj = null;
		String fullLocation = VC.EMPTY_STRING;
		String disasterClass = VC.EMPTY_STRING;
		String disasterSubType = VC.EMPTY_STRING;
		for (DbDataObject disaster : disasters.getItems()) {
			jObj = new JsonObject();
			jObj.addProperty(VC.DISASTER + VC.DOT + VC.PKID, disaster.getPkid());
			jObj.addProperty(VC.DISASTER + VC.DOT + VC.OBJECT_ID, disaster.getObjectId());
			jObj.addProperty(VC.DISASTER + VC.DOT + VC.OBJECT_TYPE, disaster.getObjectType());
			jObj.addProperty(VC.DISASTER + VC.DOT + VC.STATUS, disaster.getStatus());
			fullLocation = dbr.findLocationFullNameWithLocale((Long) disaster.getVal(VC.LOCATION_OBJ_ID), locale, svr);
			disasterClass = dbr.findLabelNameByCodeAndLocale(disaster.getVal(VC.TYPE).toString(), VC.DISASTER_MAINCLASS,
					locale, svr);
			disasterSubType = dbr.findLabelNameByCodeAndLocale(disaster.getVal(VC.TYPE_CODELIST).toString(),
					VC.SPECIFIC_DISASTER, locale, svr);
			checkIfFieldExistsAndFillJsonWithValue(disaster, VC.DISASTER, VC.DISASTER_CODE, jObj, svr);
			jObj.addProperty(VC.DISASTER + VC.DOT + VC.TYPE, disasterClass);
			checkIfFieldExistsAndFillJsonWithValue(disaster, VC.DISASTER, VC.LOCATION_OBJ_ID, jObj, svr);
			jObj.addProperty(VC.DISASTER + VC.DOT + VC.TYPE_CODELIST, disasterSubType);
			checkIfFieldExistsAndFillJsonWithValue(disaster, VC.DISASTER, VC.NAME, jObj, svr);
			checkIfFieldExistsAndFillJsonWithValue(disaster, VC.DISASTER, VC.DATE_FROM, jObj, svr);
			checkIfFieldExistsAndFillJsonWithValue(disaster, VC.DISASTER, VC.DATE_TO, jObj, svr);
			checkIfFieldExistsAndFillJsonWithValue(disaster, VC.DISASTER, VC.DATE_FROM_PHYS, jObj, svr);
			checkIfFieldExistsAndFillJsonWithValue(disaster, VC.DISASTER, VC.DATE_TO_PHYS, jObj, svr);
			jObj.addProperty(VC.DISASTER + VC.DOT + VC.LOCATION, fullLocation);
			checkIfFieldExistsAndFillJsonWithValue(disaster, VC.DISASTER, VC.YEAR, jObj, svr);
			jArray.add(jObj);
		}
	}

	/**
	 * Method that fills Json Array for physical/legal ENTITY with generic data
	 * 
	 * @param entities
	 * @param jArray
	 * @throws SvException
	 */
	public void fillEntityJsonWithGenericValues(DbDataArray entities, JsonArray jArray, String locale, DbReader dbr,
			SvReader svr) throws SvException {
		JsonObject jObj = null;
		String gender = VC.EMPTY_STRING;
		for (DbDataObject entity : entities.getItems()) {
			jObj = new JsonObject();
			jObj.addProperty(VC.ENTITY + VC.DOT + VC.PARENT_ID, entity.getParentId());
			jObj.addProperty(VC.ENTITY + VC.DOT + VC.OBJECT_ID, entity.getObjectId());
			jObj.addProperty(VC.ENTITY + VC.DOT + VC.OBJECT_TYPE, entity.getObjectType());
			jObj.addProperty(VC.ENTITY + VC.DOT + VC.STATUS, entity.getStatus());
			checkIfFieldExistsAndFillJsonWithValue(entity, VC.ENTITY, VC.ENTITY_NAME, jObj, svr);
			checkIfFieldExistsAndFillJsonWithValue(entity, VC.ENTITY, VC.ENTITY_TYPE, jObj, svr);
			checkIfFieldExistsAndFillJsonWithValue(entity, VC.ENTITY, VC.IDENTITY_CODE, jObj, svr);
			checkIfFieldExistsAndFillJsonWithValue(entity, VC.ENTITY, VC.BIRTH_DATE, jObj, svr);
			checkIfFieldExistsAndFillJsonWithValue(entity, VC.ENTITY, VC.LOCATION, jObj, svr);
			checkIfFieldExistsAndFillJsonWithValue(entity, VC.ENTITY, VC.ADDRESS, jObj, svr);
			checkIfFieldExistsAndFillJsonWithValue(entity, VC.ENTITY, VC.PHONE, jObj, svr);
			checkIfFieldExistsAndFillJsonWithValue(entity, VC.ENTITY, VC.MOBILE, jObj, svr);
			checkIfFieldExistsAndFillJsonWithValue(entity, VC.ENTITY, VC.STATE_REGISTRATION_ID, jObj, svr);
			checkIfFieldExistsAndFillJsonWithValue(entity, VC.ENTITY, VC.BPG, jObj, svr);
			if (entity.getAsString(VC.ENTITY_TYPE).equals(VC.codeValue_1)) {
				checkIfFieldExistsAndFillJsonWithValue(entity, VC.ENTITY, VC.SURNAME, jObj, svr);
				if (entity.getVal(VC.GENDER) != null) {
					gender = dbr.findLabelNameByCodeAndLocale(entity.getAsString(VC.GENDER), VC.ENTITY_GENDER, locale,
							svr);
					jObj.addProperty(VC.ENTITY + VC.DOT + VC.GENDER, gender);
				}
			}
			jArray.add(jObj);
		}
	}

	/**
	 * Method that fills Json Array for SVAROG_ORG_UNITS with translated data
	 * 
	 * @param orgUnits
	 * @param jArray
	 * @param svr
	 * @throws SvException
	 */
	public void fillOrgUnitsJsonWithTranslatedValues(DbDataArray orgUnits, JsonArray jArray, DbReader dbr, SvReader svr)
			throws SvException {
		JsonObject jObj = null;
		String name = VC.EMPTY_STRING;
		String translatedName = VC.EMPTY_STRING;
		String translatedParent = VC.EMPTY_STRING;
		Long parentOuId = 0L;
		DbDataObject parentOrgUnit = null;
		for (DbDataObject orgUnit : orgUnits.getItems()) {
			jObj = new JsonObject();
			name = orgUnit.getVal(VC.NAME).toString();
			translatedName = dbr.findDboOrgUnitName(name, svr);
			parentOuId = Long.parseLong(orgUnit.getVal(VC.PARENT_OU_ID).toString());
			if (parentOuId == 49) {
				translatedParent = VC.HEADQUARTER;
			} else {
				parentOrgUnit = svr.getObjectById(parentOuId, svCONST.OBJECT_TYPE_ORG_UNITS, null);
				translatedParent = dbr.findDboOrgUnitName(parentOrgUnit.getVal(VC.NAME).toString(), svr);
			}
			jObj.addProperty(VC.SVAROG_ORG_UNITS + VC.DOT + VC.OBJECT_ID, orgUnit.getObjectId());
			jObj.addProperty(VC.SVAROG_ORG_UNITS + VC.DOT + VC.OBJECT_TYPE, orgUnit.getObjectType());
			jObj.addProperty(VC.SVAROG_ORG_UNITS + VC.DOT + VC.STATUS, orgUnit.getStatus());
			jObj.addProperty(VC.SVAROG_ORG_UNITS + VC.DOT + VC.NAME, translatedName);
			jObj.addProperty(VC.SVAROG_ORG_UNITS + VC.DOT + VC.PARENT_OU_ID, translatedParent);
			checkIfFieldExistsAndFillJsonWithValue(orgUnit, VC.SVAROG_ORG_UNITS, VC.ORG_UNIT_TYPE, jObj, svr);
			jObj.addProperty(VC.SVAROG_ORG_UNITS + VC.DOT + VC.CODE, name);
			jArray.add(jObj);
		}
	}

	/**
	 * Method used to dynamically create Json objects and fill JsonArray
	 * 
	 * @param jArray
	 * @param key
	 * @param tableName
	 * @param fieldName
	 * @param name
	 * @param filterable
	 * @param visible
	 * @param resizable
	 * @param editable
	 */
	public void fillJsonObjectWithValues(JsonArray jArray, String key, String tableName, String fieldName, String name,
			Boolean filterable, Boolean visible, Boolean resizable, Boolean editable) {
		JsonObject jObj = new JsonObject();
		jObj.addProperty("key", key);
		jObj.addProperty(VC.TABLE_NAME, tableName);
		jObj.addProperty(VC.FIELD_NAME, fieldName);
		jObj.addProperty("name", name);
		if (filterable != null) {
			jObj.addProperty("filterable", filterable);
		}
		if (visible != null) {
			jObj.addProperty("visible", visible);
		}
		if (resizable != null) {
			jObj.addProperty("resizable", resizable);
		}
		if (resizable != null) {
			jObj.addProperty("editable", editable);
		}
		jArray.add(jObj);
	}

	/**
	 * Method for preparing JsonArray with specific order for physical entity fields
	 * 
	 * @param table_name
	 * @param svr
	 */
	public JsonArray prepareJsonForPhysicalEntity(String tableName, String locale) {
		JsonArray jArray = new JsonArray();
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.STATUS, tableName, VC.STATUS,
				I18n.getText(locale, "perun.grid_labels.svarog_labels.status"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.ENTITY_NAME, tableName, VC.ENTITY_NAME,
				I18n.getText(locale, "entity.name"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.SURNAME, tableName, VC.SURNAME,
				I18n.getText(locale, "entity.surname"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.BIRTH_DATE, tableName, VC.BIRTH_DATE,
				I18n.getText(locale, "entity.birth_date"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.GENDER, tableName, VC.GENDER,
				I18n.getText(locale, "entity.gender"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.IDENTITY_CODE, tableName, VC.IDENTITY_CODE,
				I18n.getText(locale, "entity.identity_code"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.LOCATION, tableName, VC.LOCATION,
				I18n.getText(locale, "entity.location"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.ADDRESS, tableName, VC.ADDRESS,
				I18n.getText(locale, "entity.address"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.PHONE, tableName, VC.PHONE,
				I18n.getText(locale, "entity.phone"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.STATE_REGISTRATION_ID, tableName,
				VC.STATE_REGISTRATION_ID, I18n.getText(locale, "entity.state_registration_id"), true, true, true,
				false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.BPG, tableName, VC.BPG,
				I18n.getText(locale, "entity.bpg"), true, true, true, false);
		return jArray;
	}

	/**
	 * Method for preparing JsonArray with specific order for table
	 * SVAROG_USER_GROUPS
	 * 
	 * @param tableName
	 * @param locale
	 * @return
	 */
	public JsonArray prepareFieldListForUserGroups(String tableName, String locale) {
		JsonArray jArray = new JsonArray();
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.STATUS, tableName, VC.STATUS,
				I18n.getText(locale, "perun.grid_labels.svarog_labels.status"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.GROUP_TYPE, tableName, VC.GROUP_TYPE,
				I18n.getText(locale, "master_repo.group_type"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.GROUP_NAME, tableName, VC.GROUP_NAME,
				I18n.getText(locale, "master_repo.group_label_code"), true, true, true, false);
		return jArray;
	}

	/**
	 * Fill JsonArray with generic values for location
	 * 
	 * @param tableName
	 * @param locale
	 * @return
	 */
	public JsonArray prepareFieldListForLocation(String tableName, String locale) {
		JsonArray jArray = new JsonArray();
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.STATUS, tableName, VC.STATUS,
				I18n.getText(locale, "perun.grid_labels.svarog_labels.status"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.LEVEL_1, tableName, VC.LEVEL_1,
				I18n.getText(locale, "location.level_1"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.LEVEL_2, tableName, VC.LEVEL_2,
				I18n.getText(locale, "location.level_2"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.LEVEL_3, tableName, VC.LEVEL_3,
				I18n.getText(locale, "location.level_3"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.LEVEL_4, tableName, VC.LEVEL_4,
				I18n.getText(locale, "location.level_4"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.LEVEL_5, tableName, VC.LEVEL_5,
				I18n.getText(locale, "location.level_5"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.LEVEL_6, tableName, VC.LEVEL_6,
				I18n.getText(locale, "location.level_6"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.LATITUDE, tableName, VC.LATITUDE,
				I18n.getText(locale, "location.latitude"), false, true, false, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.LONGITUDE, tableName, VC.LONGITUDE,
				I18n.getText(locale, "location.longitude"), false, true, false, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.EXTERNAL_ID, tableName, VC.EXTERNAL_ID,
				I18n.getText(locale, "location.external_id"), false, true, false, false);
		return jArray;
	}

	/**
	 * Fill JsonArray with field list values for DISASTER with custom order
	 * 
	 * @param tableName
	 * @param locale
	 * @return
	 */
	public JsonArray prepareFieldLIstForDisaster(String tableName, String locale) {
		JsonArray jArray = new JsonArray();
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.STATUS, tableName, VC.STATUS,
				I18n.getText(locale, "perun.grid_labels.svarog_labels.status"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.DISASTER_CODE, tableName, VC.DISASTER_CODE,
				I18n.getText(locale, "disaster.disaster_code"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.TYPE, tableName, VC.TYPE,
				I18n.getText(locale, "disaster.type"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.TYPE_CODELIST, tableName, VC.TYPE_CODELIST,
				I18n.getText(locale, "disaster.specific"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.NAME, tableName, VC.NAME,
				I18n.getText(locale, "disaster.name"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.DATE_FROM, tableName, VC.DATE_FROM,
				I18n.getText(locale, "disaster.date_from"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.DATE_TO, tableName, VC.DATE_TO,
				I18n.getText(locale, "disaster.date_to"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.DATE_FROM_PHYS, tableName, VC.DATE_FROM_PHYS,
				I18n.getText(locale, "disaster.date_from_phys"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.DATE_TO_PHYS, tableName, VC.DATE_TO_PHYS,
				I18n.getText(locale, "disaster.date_to_phys"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.LOCATION, tableName, VC.LOCATION,
				I18n.getText(locale, "disaster.location"), true, true, true, false);
		return jArray;
	}

	/**
	 * Method for preparing JsonArray with specific order for table SVAROG_USERS
	 * 
	 * @param tableName
	 * @param locale
	 * @return
	 */
	public JsonArray prepareFieldListForUsers(String tableName, String locale) {
		JsonArray jArray = new JsonArray();
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.STATUS, tableName, VC.STATUS,
				I18n.getText(locale, "perun.grid_labels.svarog_labels.status"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.USER_NAME, tableName, VC.USER_NAME,
				I18n.getText(locale, "dala.login.user_name"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.FIRST_NAME, tableName, VC.FIRST_NAME,
				I18n.getText(locale, "perun.grid_labels.svarog_users.first_name"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.LAST_NAME, tableName, VC.LAST_NAME,
				I18n.getText(locale, "perun.grid_labels.svarog_users.last_name"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.E_MAIL, tableName, VC.E_MAIL,
				I18n.getText(locale, "svarog_users.e_mail"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.PIN, tableName, VC.PIN,
				I18n.getText(locale, "perun.grid_labels.svarog_users.pin"), true, true, true, false);
		return jArray;
	}

	/**
	 * Method for preparing JsonArray with specific order for legal entity fields
	 * 
	 * @param tableName
	 * @param svr
	 */
	public JsonArray prepareJsonForLegalEntity(String tableName, String locale) {
		JsonArray jArray = new JsonArray();
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.STATUS, tableName, VC.STATUS,
				I18n.getText(locale, "perun.grid_labels.svarog_labels.status"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.ENTITY_NAME, tableName, VC.ENTITY_NAME,
				I18n.getText(locale, "entity.name"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.IDENTITY_CODE, tableName, VC.IDENTITY_CODE,
				I18n.getText(locale, "entity.identity_code"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.BIRTH_DATE, tableName, VC.BIRTH_DATE,
				"Establishment Date", true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.LOCATION, tableName, VC.LOCATION,
				I18n.getText(locale, "entity.location"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.ADDRESS, tableName, VC.ADDRESS,
				I18n.getText(locale, "entity.address"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.PHONE, tableName, VC.PHONE,
				I18n.getText(locale, "entity.phone"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.MOBILE, tableName, VC.MOBILE,
				I18n.getText(locale, "entity.mobile"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.STATE_REGISTRATION_ID, tableName,
				VC.STATE_REGISTRATION_ID, I18n.getText(locale, "entity.state_registration_id"), true, true, true,
				false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.BPG, tableName, VC.BPG,
				I18n.getText(locale, "entity.bpg"), true, true, true, false);
		return jArray;
	}

	/**
	 * Method that gets the field list for table SVAROG_ORG_UNITS as JSON Array
	 * 
	 * @param tableName
	 * @param locale
	 * @return
	 */
	public JsonArray prepareFieldListForOrgUntis(String tableName, String locale) {
		JsonArray jArray = new JsonArray();
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.STATUS, tableName, VC.STATUS,
				I18n.getText(locale, "perun.grid_labels.svarog_labels.status"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.PARENT_OU_ID, tableName, VC.PARENT_OU_ID,
				I18n.getText(locale, "master_repo.parent_ou"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.ORG_UNIT_TYPE, tableName, VC.ORG_UNIT_TYPE,
				I18n.getText(locale, "master_repo.group_type"), true, true, true, false);
		fillJsonObjectWithValues(jArray, tableName + VC.DOT + VC.NAME, VC.NAME, tableName,
				I18n.getText(locale, "master_repo.org_unit"), true, true, true, false);
		return jArray;
	}

	/**
	 * Fill JSON Array with translated values for location
	 * 
	 * @param location
	 * @param jArray
	 * @param dbr
	 * @param locale
	 * @param svr
	 * @throws SvException
	 */
	public void fillLocationJsonWithGenericValues(DbDataObject location, JsonArray jArray, DbReader dbr, String locale,
			SvReader svr) throws SvException {
		JsonObject jObj = new JsonObject();
		List<String> terrUnits = Arrays.asList(VC.EMPTY_STRING, VC.STATE, VC.REGION, VC.MUNICIPALITY, VC.COMMUNITY,
				VC.VILLAGE);
		String terrUnitLabel = VC.EMPTY_STRING;
		String levelColumn = VC.EMPTY_STRING;
		jObj.addProperty(VC.LOCATION + VC.DOT + VC.OBJECT_ID, location.getObjectId());
		jObj.addProperty(VC.LOCATION + VC.DOT + VC.STATUS, location.getStatus());
		for (Integer i = 1; i < 6; ++i) {
			levelColumn = VC.LEVEL + "_" + i.toString();
			if (location.getVal(levelColumn) != null) {
				terrUnitLabel = dbr.findLabelNameByCodeAndLocale(location.getVal(levelColumn).toString(),
						terrUnits.get(i), locale, svr);
				jObj.addProperty(VC.LOCATION + VC.DOT + levelColumn, terrUnitLabel);
			}
		}
		if (location.getVal(VC.EXTERNAL_ID) != null) {
			jObj.addProperty(VC.LOCATION + VC.DOT + VC.EXTERNAL_ID, location.getAsNumber(VC.EXTERNAL_ID));
		}
		checkIfFieldExistsAndFillJsonWithValue(location, VC.LOCATION, VC.LONGITUDE, jObj, svr);
		checkIfFieldExistsAndFillJsonWithValue(location, VC.LOCATION, VC.LATITUDE, jObj, svr);
		jArray.add(jObj);
	}

	/**
	 * Fill JsonArray with values for cumulative data
	 * 
	 * @param tableName
	 * @param locale
	 * @return
	 */
	public JsonArray prepareFieldListForDlCumulative(String tableName, String locale) {
		JsonArray jArray = new JsonArray();
		fillJsonObjectWithValues(jArray, VC.DISASTER_NAME, tableName, VC.DISASTER_NAME,
				I18n.getText(locale, "dala.disaster.name"), true, true, true, false);
		fillJsonObjectWithValues(jArray, VC.DISASTER_TYPE, tableName, VC.DISASTER_TYPE,
				I18n.getText(locale, "disaster.type"), true, true, true, false);
		fillJsonObjectWithValues(jArray, VC.DISASTER_CODE, tableName, VC.DISASTER_CODE,
				I18n.getText(locale, "disaster.disaster_code"), true, true, true, false);
		fillJsonObjectWithValues(jArray, VC.DISASTER_CLAIM_ID, tableName, VC.DISASTER_CLAIM_ID,
				I18n.getText(locale, "dal.disaster_claim_id"), true, true, true, false);
		fillJsonObjectWithValues(jArray, VC.REGION, tableName, VC.REGION, I18n.getText(locale, "dala.region"), true,
				true, true, false);
		fillJsonObjectWithValues(jArray, VC.MUNICIPALITY, tableName, VC.MUNICIPALITY,
				I18n.getText(locale, "dala.municipality"), true, true, true, false);
		fillJsonObjectWithValues(jArray, VC.COMMUNITY, tableName, VC.COMMUNITY, I18n.getText(locale, "dala.community"),
				true, true, true, false);
		fillJsonObjectWithValues(jArray, VC.VILLAGE, tableName, VC.VILLAGE, I18n.getText(locale, "dala.village"), true,
				true, true, false);
		fillJsonObjectWithValues(jArray, VC.SUBSECTOR, tableName, VC.SUBSECTOR, I18n.getText(locale, "dal.subsector"),
				true, true, true, false);
		fillJsonObjectWithValues(jArray, VC.CATEGORY, tableName, VC.CATEGORY,
				I18n.getText(locale, "dl_indicators.category"), true, true, true, false);
		fillJsonObjectWithValues(jArray, VC.TYPE, tableName, VC.TYPE, I18n.getText(locale, "asset_type.type"), true,
				true, true, false);
		fillJsonObjectWithValues(jArray, VC.ADDITIONAL, tableName, VC.ADDITIONAL,
				I18n.getText(locale, "asset_type.additional"), true, true, true, false);
		fillJsonObjectWithValues(jArray, VC.TOTAL_DAMAGE, tableName, VC.TOTAL_DAMAGE,
				I18n.getText(locale, "dl_cumulative.total_damage"), true, true, true, false);
		fillJsonObjectWithValues(jArray, VC.TOTAL_LOSS, tableName, VC.TOTAL_LOSS,
				I18n.getText(locale, "dl_cumulative.total_loss"), true, true, true, false);
		fillJsonObjectWithValues(jArray, VC.TOTAL_COST, tableName, VC.TOTAL_COST,
				I18n.getText(locale, "dala.total_cost"), true, true, true, false);
		return jArray;
	}

	/**
	 * Fill filtered locations with cached data
	 * 
	 * @param level
	 * @param entityType
	 * @param jArray
	 * @param dbr
	 * @param locale
	 * @param svr
	 * @throws SvException
	 */
	public void fillFilteredLocationsJson(Integer level, String entityType, JsonArray jArray, DbReader dbr,
			String locale, SvReader svr) throws SvException {
		JsonObject jObj = null;
		List<String> terrUnits = Arrays.asList(VC.EMPTY_STRING, VC.STATE, VC.REGION, VC.MUNICIPALITY, VC.COMMUNITY,
				VC.VILLAGE);
		String levelColumn = VC.EMPTY_STRING;
		String locationCode = VC.EMPTY_STRING;
		DbDataArray filteredLocations = dbr.findDataPerSingleFilter(VC.LEVEL + "_" + level.toString(), entityType,
				DbCompareOperand.EQUAL, SvReader.getTypeIdByName(VC.LOCATION), svr);
		Map<String, String> translationCache = new HashMap<>();
		for (DbDataObject location : filteredLocations.getItems()) {
			jObj = new JsonObject();
			jObj.addProperty(VC.LOCATION + VC.DOT + VC.OBJECT_ID, location.getObjectId());
			jObj.addProperty(VC.LOCATION + VC.DOT + VC.STATUS, location.getStatus());
			for (Integer i = 1; i < 6; ++i) {
				levelColumn = VC.LEVEL + "_" + i.toString();
				if (location.getVal(levelColumn) != null) {
					locationCode = location.getAsString(levelColumn);
					if (!translationCache.containsKey(locationCode)) {
						translationCache.put(locationCode,
								dbr.findLabelNameByCodeAndLocale(locationCode, terrUnits.get(i), locale, svr));
					}
					jObj.addProperty(VC.LOCATION + VC.DOT + levelColumn, translationCache.get(locationCode));
				}
			}
			if (location.getVal(VC.EXTERNAL_ID) != null) {
				jObj.addProperty(VC.LOCATION + VC.DOT + VC.EXTERNAL_ID, location.getAsNumber(VC.EXTERNAL_ID));
			}
			checkIfFieldExistsAndFillJsonWithValue(location, VC.LOCATION, VC.LONGITUDE, jObj, svr);
			checkIfFieldExistsAndFillJsonWithValue(location, VC.LOCATION, VC.LATITUDE, jObj, svr);
			jArray.add(jObj);
		}
	}
}
