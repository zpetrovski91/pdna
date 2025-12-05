package com.prtech.pdna;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.ws.rs.core.MultivaluedMap;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.joda.time.DateTime;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.prtech.svarog.I18n;
import com.prtech.svarog.SvCore;
import com.prtech.svarog.SvException;
import com.prtech.svarog.SvLink;
import com.prtech.svarog.SvReader;
import com.prtech.svarog.SvSecurity;
import com.prtech.svarog.SvSequence;
import com.prtech.svarog.SvUtil;
import com.prtech.svarog.SvWriter;
import com.prtech.svarog.svCONST;
import com.prtech.svarog_common.DbDataArray;
import com.prtech.svarog_common.DbDataObject;
import com.prtech.svarog_common.DbSearchCriterion;
import com.prtech.svarog_common.DbSearchExpression;
import com.prtech.svarog_common.DbSearchCriterion.DbCompareOperand;

import objects.calculation.DAL;
import objects.calculation.DALAquaculture;
import objects.calculation.DALCrops;
import objects.calculation.DALFisheries;
import objects.calculation.DALForestry;
import objects.calculation.DALLivestock;
import objects.calculation.DLIndicators;

public class DbWriter {

	static final Logger log4j = LogManager.getLogger(DbWriter.class.getName());

	/**
	 * Method in which we generate id for the new Disaster_claim
	 * 
	 * @param svr
	 * @return String
	 */
	public String generateUniqueId(String tableName, SvReader svr) throws SvException {
		Long objType = SvCore.getTypeIdByName(tableName);
		String sequence = VC.EMPTY_STRING;
		String generateId = VC.EMPTY_STRING;
		try (SvSequence svs = new SvSequence(svr.getSessionId())) {
			Long seqId = svs.getSeqNextVal(objType.toString(), false);
			Thread.sleep(2);
			sequence = String.format("%06d", Integer.valueOf(seqId.toString()));
			generateId = objType + sequence;
			svs.dbCommit();
		} catch (SvException | InterruptedException e) {
			log4j.error(e);
		}
		return generateId;
	}

	/**
	 * Method in which we generate Json object for given Asset_Claim
	 * 
	 * @param calculation
	 * @param assetClaim
	 * @param svr
	 * @return JsonObject
	 */
	protected JsonObject generateAssetClaimJsonObject(DbDataObject calculation, DbDataObject assetClaim, String locale,
			DbDataObject assetType, DbReader dbr, SvReader svr) throws NumberFormatException, SvException {
		JsonObject obj = new JsonObject();
		String commodityOrAsset = VC.EMPTY_STRING;
		String location = VC.EMPTY_STRING;
		if (assetClaim != null) {
			obj.addProperty(VC.ASSET_CLAIM_ID, assetClaim.getObjectId());
			if (assetClaim.getVal(VC.PROPERTY_NAME) != null) {
				obj.addProperty(VC.PROPERTY_NAME, assetClaim.getVal(VC.PROPERTY_NAME).toString());
			}
			commodityOrAsset = dbr.getAssetTypeTranslatedName(assetType, locale, svr);
			location = dbr.findLocationFullNameWithLocale(
					Long.parseLong(assetClaim.getVal(VC.LOCATION_OBJ_ID).toString()), locale, svr);
			obj.addProperty(VC.COMMODITY_OR_ASSET, commodityOrAsset);
			obj.addProperty(VC.LOCATION, location);
		} else {
			obj.addProperty(VC.PROPERTY_NAME, VC.TOTAL_CALCULATED);
		}
		obj.addProperty(VC.DAMAGE, calculation.getVal(VC.DAMAGE).toString());
		obj.addProperty(VC.LOSS, calculation.getVal(VC.LOSS).toString());
		obj.addProperty(VC.TOTAL_COST, calculation.getVal(VC.TOTAL_COST).toString());

		return obj;
	}

	/**
	 * Method that creates Json Objects of DAL total damage and loss per region
	 * 
	 * @param region
	 * @param disaster
	 * @param dbr
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public JsonObject generateDALJObjectByRegion(String region, DbDataObject disaster, DbReader dbr, SvReader svr)
			throws SvException {
		JsonObject objRegion = new JsonObject();
		JsonObject objSubsector = new JsonObject();
		JsonObject objTotal = new JsonObject();
		JsonObject regionNameObj = new JsonObject();
		BigDecimal sumDamage = new BigDecimal(0);
		BigDecimal sumLoss = new BigDecimal(0);
		Long locationObjId = 0L;
		DbDataArray assetClaims = new DbDataArray();
		DbDataArray claimCalculations = new DbDataArray();
		DbDataArray valuations = new DbDataArray();
		DbDataObject location = new DbDataObject();
		DbDataObject assetClaim = new DbDataObject();
		DbDataObject assetType = new DbDataObject();
		String subsector = VC.EMPTY_STRING;
		String subsectorLabel = VC.EMPTY_STRING;
		String totalLossStr = VC.EMPTY_STRING;
		String totalDamageStr = VC.EMPTY_STRING;
		String damage = VC.EMPTY_STRING;
		String loss = VC.EMPTY_STRING;
		JsonObject inner = null;
		DbDataArray disasterClaims = svr.getObjectsByParentId(disaster.getObjectId(),
				SvReader.getTypeIdByName(VC.DISASTER_CLAIM), null);
		for (DbDataObject disasterClaim : disasterClaims.getItems()) {
			assetClaims = svr.getObjectsByParentId(disasterClaim.getObjectId(),
					SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);
			for (DbDataObject ac : assetClaims.getItems()) {
				locationObjId = Long.parseLong(ac.getVal(VC.LOCATION_OBJ_ID).toString());
				location = svr.getObjectById(locationObjId, SvReader.getTypeIdByName(VC.LOCATION), null);
				if (location.getVal(VC.LEVEL_2).toString().equals(region)) {
					claimCalculations = svr.getObjectsByParentId(ac.getObjectId(),
							SvReader.getTypeIdByName(VC.CLAIM_CALCULATION), null);
					if (claimCalculations != null && !claimCalculations.isEmpty()) {
						valuations.addDataItem(claimCalculations.get(0));
					}
				}
			}
		}
		String region_translated = dbr.findLabelNameByCode(region, VC.REGION, svr);
		regionNameObj.addProperty("region-name", region_translated);
		objRegion.add("region-heading", regionNameObj);
		for (DbDataObject valuation : valuations.getItems()) {
			assetClaim = svr.getObjectById(valuation.getParentId(), SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);
			assetType = svr.getObjectById((Long) assetClaim.getVal(VC.ASSET_TYPE_ID),
					SvReader.getTypeIdByName(VC.ASSET_TYPE), null);
			subsector = assetType.getVal(VC.SUBSECTOR).toString();
			switch (subsector) {
			case VC.codeValue_1:
				subsectorLabel = "crops";
				break;
			case VC.codeValue_2:
				subsectorLabel = "livestock";
				break;
			case VC.codeValue_3:
				subsectorLabel = "aquaculture";
				break;
			case VC.codeValue_4:
				subsectorLabel = "fishery";
				break;
			case VC.codeValue_5:
				subsectorLabel = "forestry";
				break;
			case VC.codeValue_6:
				subsectorLabel = "items";
			default:
				break;
			}
			objSubsector = new JsonObject();
			totalLossStr = valuation.getVal(VC.LOSS).toString();
			totalDamageStr = valuation.getVal(VC.DAMAGE).toString();
			if (objRegion.has(subsectorLabel)) {
				inner = objRegion.get(subsectorLabel).getAsJsonObject();
				damage = inner.get("damage").toString();
				damage = damage.substring(1, damage.length() - 1);
				loss = inner.get("loss").toString();
				loss = loss.substring(1, loss.length() - 1);
				BigDecimal newDamage = new BigDecimal(0);
				BigDecimal newLoss = new BigDecimal(0);
				newDamage = newDamage.add(new BigDecimal(damage)).add(new BigDecimal(totalDamageStr));
				newLoss = newLoss.add(new BigDecimal(loss)).add(new BigDecimal(totalLossStr));
				objSubsector.addProperty("damage", newDamage.toString());
				objSubsector.addProperty("loss", newLoss.toString());
				sumLoss = sumLoss.add(new BigDecimal(totalLossStr));
				sumDamage = sumDamage.add(new BigDecimal(totalDamageStr));
			} else {
				objSubsector.addProperty("damage", totalDamageStr);
				objSubsector.addProperty("loss", totalLossStr);
				sumLoss = sumLoss.add(new BigDecimal(totalLossStr));
				sumDamage = sumDamage.add(new BigDecimal(totalDamageStr));
			}
			objRegion.add(subsectorLabel, objSubsector.getAsJsonObject());
		}
		BigDecimal sum = new BigDecimal(0);
		sum = sum.add(sumDamage);
		sum = sum.add(sumLoss);
		objTotal.addProperty("damage", sumDamage.toString());
		objTotal.addProperty("loss", sumLoss.toString());
		objTotal.addProperty("total_damage_loss", sum.toString());
		objRegion.add("total", objTotal.getAsJsonObject());

		return objRegion;
	}

	/**
	 * Method that creates a JSON object for a table object
	 * 
	 * @param fieldsNames
	 * @param dbo
	 * @param svr
	 * @return
	 */
	public JsonObject generateTableObject(ArrayList<String> fieldsNames, DbDataObject dbo, SvReader svr) {
		JsonObject obj = new JsonObject();
		if (!fieldsNames.isEmpty() && !Objects.isNull(dbo)) {
			obj.addProperty(VC.STATUS, dbo.getStatus());
			for (int i = 0; i < fieldsNames.size(); i++) {
				String fieldName = fieldsNames.get(i);
				if (!Objects.isNull(dbo.getVal(fieldName))) {
					obj.addProperty(fieldName, dbo.getVal(fieldName).toString());
				} else {
					obj.addProperty(fieldName, VC.EMPTY_STRING);
				}
			}
		}
		return obj;
	}

	public JsonObject getCldData(DbDataObject cld, String secondTableName, DbDataObject additional, DbReader dbr,
			SvReader svr) {
		JsonObject obj = new JsonObject();
		if (!Objects.isNull(cld)) {
			obj.addProperty("CLD_BASIC.OBJECT_ID", cld.getObjectId());
			obj.addProperty("CLD_BASIC.STATUS", cld.getStatus());
			obj.addProperty("CLD_BASIC.YIELD_REDUCTION", Double.valueOf(cld.getVal(VC.YIELD_REDUCTION).toString()));
			obj.addProperty("CLD_BASIC.RECOVERY_COST", Double.valueOf(cld.getVal(VC.RECOVERY_COST).toString()));
			obj.addProperty("CLD_BASIC.RETURN_REVENUE", Double.valueOf(cld.getVal(VC.RETURN_REVENUE).toString()));

			if (!Objects.isNull(additional) && !secondTableName.equals(VC.EMPTY_STRING)) {
				switch (secondTableName) {
				case VC.CLD_CROPS_ANNUAL:
					obj.addProperty("CLD_BASIC.IS_REPLANT_POSSIBLE",
							additional.getVal(VC.IS_REPLANT_POSSIBLE).toString());
					/*
					 * obj.addProperty("CLD_BASIC.REPLANTING_COST",
					 * Double.valueOf(additional.getVal(VC.REPLANTING_COST).toString()));
					 */
					if (additional.getVal(VC.REPLANTED_INCOME) != null) {
						obj.addProperty("CLD_BASIC.REPLANTED_INCOME",
								Double.valueOf(additional.getVal(VC.REPLANTED_INCOME).toString()));
					} else {
						obj.addProperty("CLD_BASIC.REPLANTED_INCOME", Double.valueOf(0));
					}
					break;
				case VC.CLD_CROPS_PERENNIAL:
					/*
					 * obj.addProperty("CLD_BASIC.REPLANTING_COST",
					 * Double.valueOf(additional.getVal(VC.REPLANTING_COST).toString()));
					 */
					obj.addProperty("CLD_BASIC.YRS_UNTIL_PRODUCTIVE",
							Double.valueOf(additional.getVal(VC.YRS_UNTIL_PRODUCTIVE).toString()));
					obj.addProperty("CLD_BASIC.YRS_UNTIL_RECOVER",
							Double.valueOf(additional.getVal(VC.YRS_UNTIL_RECOVER).toString()));
					break;
				case VC.CLD_LIVESTOCK:
					/*
					 * obj.addProperty("CLD_BASIC.AVG_WEIGHT_DEAD",
					 * Double.valueOf(additional.getVal(VC.AVG_WEIGHT_DEAD).toString()));
					 */
					break;
				case VC.CLD_FISHERY:
					obj.addProperty("CLD_BASIC.DAYS_REDUCED_CAPTURE",
							Double.valueOf(additional.getVal(VC.DAYS_REDUCED_CAPTURE).toString()));
					break;
				case VC.CLD_FORESTRY:
					/*
					 * obj.addProperty("CLD_BASIC.AVG_YEARLY_INFLATION",
					 * Double.valueOf(additional.getVal(VC.AVG_YEARLY_INFLATION).toString()));
					 * obj.addProperty("CLD_BASIC.AGE_TIMBER_STANDS",
					 * Double.valueOf(additional.getVal(VC.AGE_TIMBER_STANDS).toString()));
					 * obj.addProperty("CLD_BASIC.TIMBER_VOLUME",
					 * Double.valueOf(additional.getVal(VC.TIMBER_VOLUME).toString()));
					 */
					break;
				default:
					break;
				}
			}
		}
		return obj;
	}

	/**
	 * Method for linking Entity or Location with Disaster_claim and checks if the
	 * objects are already linked
	 */
	public static boolean linkObjectAndDisasterClaim(Long disasterClaimObjId, String objectTableName, Long objId,
			SvLink svl, SvReader svr, SvWriter svw) throws SvException {
		Long typeId;
		DbDataObject entityOrLocation = new DbDataObject();
		DbDataObject dbLinkType;
		DbDataArray linkedObj;
		DbDataObject disasterclaim = svr.getObjectById(disasterClaimObjId, SvReader.getTypeIdByName(VC.DISASTER_CLAIM),
				null);
		String linkType = VC.EMPTY_STRING;
		if (objectTableName.equals(VC.ENTITY)) {
			linkType = VC.ENTITY_DISASTER_CLAIM;
		} else {
			linkType = VC.LOCATION_DISASTER_CLAIM;
		}
		typeId = SvReader.getTypeIdByName(objectTableName);
		dbLinkType = SvCore.getLinkType(linkType, SvReader.getTypeIdByName(objectTableName),
				SvReader.getTypeIdByName(VC.DISASTER_CLAIM));
		linkedObj = svr.getObjectsByLinkedId(disasterclaim.getObjectId(), SvReader.getTypeIdByName(VC.DISASTER_CLAIM),
				dbLinkType, SvReader.getTypeIdByName(objectTableName), true, null, null, null);
		if (!linkedObj.isEmpty()) {
			Long linkedObjId = linkedObj.get(0).getObjectId();
			if (linkedObjId.equals(objId)) {
				return false;
			}
			DbDataObject link = DbReader.findLink(linkedObjId, disasterClaimObjId, linkType, svr);
			svw.deleteObject(link);
		}
		entityOrLocation = svr.getObjectById(objId, typeId, null);
		svl.linkObjects(entityOrLocation, disasterclaim, linkType, VC.EMPTY_STRING, true);
		return true;
	}

	public void saveOrEditDALCalc(String dal_by, Long disaster_id, Long disasterClaimId, String subsector,
			String region, DbDataObject oldDAL1, DbDataObject dal1, DbDataObject dalSubsector, DbReader dbr,
			SvReader svr, SvWriter svw) throws SvException {

		if (Objects.isNull(oldDAL1)) {
			svw.saveObject(dal1);
			DbDataObject findDal1FromDatabase = dbr.findDALCalculationObject(dal_by, disaster_id, null, disasterClaimId,
					subsector, region, svr);
			dalSubsector.setParentId(findDal1FromDatabase.getObjectId());
			svw.saveObject(dalSubsector);
		} else {
			DbDataArray dba = new DbDataArray();
			dba.addDataItem(dal1);
			dba.addDataItem(dalSubsector);

			boolean haveChangesInCalculation = dbr.chekIfCalculationsAreEqual(oldDAL1, dba, svr);
			if (haveChangesInCalculation) {
				oldDAL1 = DAL.setValues(dal1, oldDAL1);
				DbDataObject oldDALSubsector = dbr.findDALSubsectorObjectByParentId(oldDAL1, svr);
				if (!Objects.isNull(oldDALSubsector)) {
					switch (subsector) {
					case VC.codeValue_1:
						new DALCrops().setValues(oldDALSubsector, dalSubsector);
						break;
					case VC.codeValue_2:
						new DALLivestock().setValues(oldDALSubsector, dalSubsector);
						break;
					case VC.codeValue_3:
						new DALAquaculture().setValues(oldDALSubsector, dalSubsector);
						break;
					case VC.codeValue_4:
						new DALFisheries().setValues(oldDALSubsector, dalSubsector);
						break;
					case VC.codeValue_5:
						new DALForestry().setValues(oldDALSubsector, dalSubsector);
						break;
					default:
						break;
					}
					svw.saveObject(oldDALSubsector);
				} else {
					dalSubsector.setParentId(oldDAL1.getObjectId());
					svw.saveObject(dalSubsector);
				}
				svw.saveObject(oldDAL1);
			}
		}
	}

	public JsonObject generateLocationCustomObject(DbDataObject location, DbReader dbr, SvReader svr)
			throws SvException {
		JsonObject jObj = new JsonObject();
		String level = location.getVal(VC.LEVEL).toString();
		String translatedValue = VC.EMPTY_STRING;
		String code = VC.EMPTY_STRING;
		String codeList = VC.EMPTY_STRING;
		switch (level) {
		case VC.codeValue_1:
			code = location.getVal(VC.LEVEL_1).toString();
			codeList = VC.STATE;
			break;
		case VC.codeValue_2:
			code = location.getVal(VC.LEVEL_2).toString();
			codeList = VC.REGION;
			break;
		case VC.codeValue_3:
			code = location.getVal(VC.LEVEL_3).toString();
			codeList = VC.MUNICIPALITY;
			break;
		case VC.codeValue_4:
			code = location.getVal(VC.LEVEL_4).toString();
			codeList = VC.COMMUNITY;
			break;
		case VC.codeValue_5:
			code = location.getVal(VC.LEVEL_5).toString();
			break;
		case VC.codeValue_6:
			code = location.getVal(VC.LEVEL_6).toString();
			break;
		default:
			break;
		}

		if (!codeList.equals(VC.EMPTY_STRING)) {
			translatedValue = dbr.findLabelNameByCode(code, codeList, svr);
			jObj = location.toSimpleJson();
			jObj.addProperty("TRANSLATED_VALUE", translatedValue);
			jObj.addProperty("LOCATION_CODE", code);
		}

		return jObj;
	}

	public void grantPermissions(DbDataObject dboSID, DbDataArray dbaCurrentAclObjects, List<String> list, SvReader svr)
			throws SvException {
		try (SvSecurity svs = new SvSecurity(svr)) {
			for (String permissionCode : list) {
				if (!Validations.checkIfDbDataArrayContainsPermission(dbaCurrentAclObjects, permissionCode))
					if (Validations.dboUserGroupHasPermission(dboSID, permissionCode, svr))
						svs.revokePermission(dboSID, permissionCode);
					else
						svs.grantPermission(dboSID, permissionCode);
			}
		}
	}

	public DbDataObject createDefaultTestUser(String userName, String firstName, String lastName, String email,
			String pin, String password, SvReader svr) throws SvException {
		DbDataObject dboUser = new DbReader().searchDbObjectBySingleFilter(svCONST.OBJECT_TYPE_USER, "USER_NAME",
				userName, svr);
		if (dboUser == null) {
			dboUser = new DbDataObject();
			dboUser.setObjectType(svCONST.OBJECT_TYPE_USER);
			dboUser.setVal(VC.USER_TYPE, "INTERNAL");
			dboUser.setVal(VC.USER_UID, SvUtil.getUUID());
			dboUser.setVal(VC.USER_NAME, userName);
			dboUser.setVal(VC.FIRST_NAME, firstName);
			dboUser.setVal(VC.LAST_NAME, lastName);
			dboUser.setVal(VC.pin, pin);
			dboUser.setVal(VC.E_MAIL, email);
			dboUser.setVal(VC.PASSWORD_HASH, SvUtil.getMD5(SvUtil.getMD5(password)));
		} else {
			throw (new SvException("error.createUser.userAlreadyExist", svr.getInstanceUser()));
		}
		return dboUser;
	}

	/**
	 * Method that creates user given the provided parameters with single encrption
	 * 
	 * @param userName
	 * @param firstName
	 * @param lastName
	 * @param email
	 * @param pin
	 * @param password
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public DbDataObject createDefaultTestUserWithSingleEncription(String userName, String firstName, String lastName,
			String email, String pin, String password, SvReader svr) throws SvException {
		DbDataObject dboUser = new DbReader().searchDbObjectBySingleFilter(svCONST.OBJECT_TYPE_USER, VC.USER_NAME,
				userName, svr);
		if (dboUser == null) {
			dboUser = new DbDataObject();
			dboUser.setObjectType(svCONST.OBJECT_TYPE_USER);
			dboUser.setVal(VC.USER_TYPE, "INTERNAL");
			dboUser.setVal(VC.USER_UID, SvUtil.getUUID());
			dboUser.setVal(VC.USER_NAME, userName);
			dboUser.setVal(VC.FIRST_NAME, firstName);
			dboUser.setVal(VC.LAST_NAME, lastName);
			dboUser.setVal(VC.PIN, pin);
			dboUser.setVal(VC.E_MAIL, email);
			dboUser.setVal(VC.PASSWORD_HASH, SvUtil.getMD5(password));
		} else {
			throw (new SvException(VC.dala_error_existing_user, svr.getInstanceUser()));
		}
		return dboUser;
	}

	/**
	 * Method that creates svarog links between users and groups
	 * 
	 * @param linkTypeObjId
	 * @param dbo1
	 * @param dbo2
	 * @return
	 */
	public DbDataObject createSvarogLink(Long linkTypeObjId, DbDataObject dbo1, DbDataObject dbo2) {
		DbDataObject dbLink = new DbDataObject();
		dbLink.setObjectType(svCONST.OBJECT_TYPE_LINK);
		dbLink.setVal(VC.LINK_TYPE_ID, linkTypeObjId);
		dbLink.setVal(VC.LINK_OBJ_ID_1, dbo1.getObjectId());
		dbLink.setVal(VC.LINK_OBJ_ID_2, dbo2.getObjectId());
		return dbLink;
	}

	/**
	 * Create custom ACL objects
	 * 
	 * @param permission
	 * @return
	 */
	public DbDataObject createCustomDboAcl(String permission) {
		DbDataObject dboCustomAcl = new DbDataObject();
		dboCustomAcl.setObjectType(svCONST.OBJECT_TYPE_ACL);
		dboCustomAcl.setVal(VC.ACCESS_TYPE, "READ");
		dboCustomAcl.setVal(VC.ACL_OBJECT_ID, 0L);
		dboCustomAcl.setVal(VC.ACL_OBJECT_TYPE, 50L);
		dboCustomAcl.setVal(VC.ACL_CONFIG_UNQ, permission);
		dboCustomAcl.setVal(VC.LABEL_CODE, permission);
		return dboCustomAcl;
	}

	/**
	 * Method that creates DL_INDICATOR OBJECT
	 * 
	 * @return
	 * @throws SvException
	 */
	public List<DbDataObject> createDboIndicator(DLIndicators indicators) throws SvException {
		List<DbDataObject> dboIndicators = new ArrayList<>();
		DbDataObject dboIndicator = null;
		List<String> indicatorCodes = indicators.getIndicatorCodes();
		DateTime calcDate = indicators.getCalcDate();
		Long calcNumber = indicators.getCalcNumber();
		String subsector = indicators.getSubsector();
		String category = indicators.getCategory();
		Long parentId = indicators.getParentId();
		int position = 0;
		for (BigDecimal indicatorValue : indicators.getIndicatorValues()) {
			dboIndicator = new DbDataObject();
			dboIndicator.setObjectType(SvReader.getTypeIdByName(VC.DL_INDICATORS));
			dboIndicator.setParentId(parentId);
			dboIndicator.setVal(VC.CALC_DATE, calcDate);
			dboIndicator.setVal(VC.CALC_NUMBER, calcNumber);
			dboIndicator.setVal(VC.SUBSECTOR, subsector);
			dboIndicator.setVal(VC.CATEGORY, category);
			dboIndicator.setVal(VC.INDICATOR_CODE, indicatorCodes.get(position++));
			dboIndicator.setVal(VC.VALUE, indicatorValue);
			dboIndicators.add(dboIndicator);
		}
		return dboIndicators;
	}

	/**
	 * Create SVAROG_CODE object
	 * 
	 * @param codeValue
	 * @param labelCode
	 * @param parenLabelValue
	 * @param dbr
	 * @param svr
	 * @param svw
	 * @throws SvException
	 */
	public void createCustomCode(String codeValue, String labelCode, String parenLabelValue, DbReader dbr, SvReader svr,
			SvWriter svw) throws SvException {
		DbDataObject dbo = new DbDataObject();
		dbo.setObjectType(svCONST.OBJECT_TYPE_CODE);
		dbo.setParentId(dbr.findCodelistObjectId(parenLabelValue, svr));
		dbo.setVal(VC.CODE_TYPE, null);
		dbo.setVal(VC.CODE_VALUE, codeValue);
		dbo.setVal(VC.LABEL_CODE, labelCode);
		dbo.setVal(VC.SORT_ORDER, 0L);
		dbo.setVal(VC.PARENT_CODE_VALUE, parenLabelValue);
		svw.saveObject(dbo);
	}

	/**
	 * Create custom SVAROG_LABEL object
	 * 
	 * @param labelCode
	 * @param labelText
	 * @param localeId
	 * @param svr
	 * @param svw
	 * @throws SvException
	 */
	public void createCustomLabel(String labelCode, String labelText, String localeId, SvReader svr, SvWriter svw)
			throws SvException {
		if (localeId.equals(VC.EMPTY_STRING)) {
			localeId = "en_US";
		}
		DbDataObject localeObj = new DbReader().searchDbObjectBySingleFilter(svCONST.OBJECT_TYPE_LOCALE, "LOCALE_ID",
				localeId, svr);

		DbDataObject dbo = new DbDataObject();
		dbo.setObjectType(svCONST.OBJECT_TYPE_LABEL);
		dbo.setParentId(localeObj.getObjectId());
		dbo.setVal(VC.LABEL_CODE, labelCode);
		dbo.setVal(VC.LABEL_TEXT, labelText);
		dbo.setVal(VC.LOCALE_ID, localeId);
		svw.saveObject(dbo);
		I18n.invalidateLabelsCache(dbo);
	}

	/**
	 * Method that creates SVAROG_ACL object if does not exist
	 * 
	 * @param labelCode
	 * @param aclConfigUnq
	 * @param aclObjectType
	 * @param accessType
	 * @param shouldCommit
	 * @param svw
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public void createAclObject(String labelCode, String aclConfigUnq, Long aclObjectType, String accessType,
			boolean shouldCommit, DbReader dbr, SvWriter svw, SvReader svr) throws SvException {
		DbDataObject searchedObject = dbr.checkIfACLexists(svCONST.OBJECT_TYPE_ACL, labelCode, accessType, svr);
		if (searchedObject == null) {
			DbDataObject aclObject = new DbDataObject();
			aclObject.setObjectType(svCONST.OBJECT_TYPE_ACL);
			aclObject.setVal(VC.LABEL_CODE, labelCode);
			aclObject.setVal(VC.ACL_CONFIG_UNQ, aclConfigUnq);
			aclObject.setVal(VC.ACL_OBJECT_TYPE, aclObjectType);
			aclObject.setVal(VC.ACCESS_TYPE, accessType);
			aclObject.setVal(VC.ACL_OBJECT_ID, 0);
			svw.saveObject(aclObject, shouldCommit);
		} else {
			log4j.info("ACL object " + labelCode + " ,already exists.");
		}
	}

	/**
	 * Method that attaches permissions for given user group
	 * 
	 * @param dboGroup
	 * @param permissionType
	 * @param permissions
	 * @param shouldCommit
	 * @param svr
	 * @param svc
	 * @throws SvException
	 */
	public void attachPermissions(DbDataObject dboGroup, String permissionType, ArrayList<String> permissions,
			Boolean shouldCommit, SvReader svr, SvSecurity svc) throws SvException {
		if (setSidPermission(shouldCommit, dboGroup.getVal(VC.GROUP_NAME).toString(), svCONST.OBJECT_TYPE_GROUP,
				permissions, VC.GRANT, svr, svc))
			log4j.info(permissionType + " permissions granted.");
		else
			log4j.info(permissionType + " permissions not granted.");
	}

	/**
	 * Method that revokes permissions for given user group
	 * 
	 * @param dboGroup
	 * @param permissionType
	 * @param permissions
	 * @param shouldCommit
	 * @param svr
	 * @param svc
	 * @throws SvException
	 */
	public void revokePermissions(DbDataObject dboGroup, String permissionType, ArrayList<String> permissions,
			Boolean shouldCommit, SvReader svr, SvSecurity svc) throws SvException {
		if (setSidPermission(shouldCommit, dboGroup.getVal(VC.GROUP_NAME).toString(), svCONST.OBJECT_TYPE_GROUP,
				permissions, VC.REVOKE, svr, svc))
			log4j.info(permissionType + " permissions revoked.");
		else
			log4j.info(permissionType + " permissions not revoked.");
	}

	/**
	 * Method that sets a permission to a given user group.
	 * 
	 * @param accessType
	 * @param shouldCommit
	 * @param sidName
	 * @param sidType
	 * @param permissionKeys
	 * @param operation
	 * @param svr
	 * @param svs
	 * @return
	 */
	public boolean setSidPermission(Boolean shouldCommit, String sidName, Long sidType,
			ArrayList<String> permissionKeys, String operation, SvReader svr, SvSecurity svs) {
		DbDataObject sid = null;
		try {
			svs.setAutoCommit(false);
			sid = svs.getSid(sidName, sidType);
			for (String permissionKey : permissionKeys) {
				log4j.info(permissionKey.trim());
				if (operation.equals(VC.GRANT))
					svs.grantPermission(sid, permissionKey.trim());
				else if (operation.equals(VC.REVOKE))
					svs.revokePermission(sid, permissionKey.trim());
				else
					log4j.info("Operation must be either GRANT or REVOKE, Wrong operation:" + operation);
			}
			if (shouldCommit) {
				svs.dbCommit();
			}
		} catch (SvException e) {
			log4j.info(e);
			return false;
		}
		return true;
	}

	/**
	 * Method that links SVAROG_ORG_UNIT with SVAROG_USER
	 * 
	 * @param dboUser
	 * @param dboOrgUnit
	 * @param linkTypeObjId
	 * @param dbr
	 * @param svl
	 * @param svr
	 * @param svw
	 * @return
	 * @throws SvException
	 */
	public String linkOrgUnitsWithUser(DbDataObject dboUser, DbDataObject dboOrgUnit, Long linkTypeObjId, DbReader dbr,
			SvLink svl, SvReader svr, SvWriter svw) throws SvException {
		String result = VC.EMPTY_STRING;
		DbDataObject delOrgUnit = new DbDataObject();
		DbDataObject dbLinkObj = new DbDataObject();
		Long userObjId = dboUser.getObjectId();
		boolean proceed = true;
		String unitName = dboOrgUnit.getVal(VC.NAME).toString();
		List<String> unitNames = dbr.getAllOrgUnitNamesPerUserNoSkip(dboUser, svr);
		if (unitNames.contains(VC.HEADQUARTER)) {
			result = VC.dala_error_user_to_org_unit_attached;
			proceed = false;
		} else {
			for (String name : unitNames) {
				if (unitName.startsWith(name)) {
					result = VC.dala_error_user_to_org_unit_attached;
					proceed = false;
					break;
				}
			}
		}
		if (proceed) {
			svl.linkObjects(dboUser, dboOrgUnit, VC.POA, null, false, true);
			result = VC.dala_success_attached_user_to_org_unit;
			for (String name : unitNames) {
				if (name.startsWith(unitName)) {
					delOrgUnit = dbr.searchDbObjectBySingleFilter(svCONST.OBJECT_TYPE_ORG_UNITS, VC.NAME, name, svr);
					dbLinkObj = dbr.getLinkObject(userObjId, delOrgUnit.getObjectId(), linkTypeObjId, svr);
					svw.deleteObject(dbLinkObj);
				}
			}
		}
		return result;
	}

	/**
	 * Method that links all sub-Org units according external ID
	 * 
	 * @param dboUserOrGroup User or Group db instance
	 * @param externalId     Org unit external ID
	 * @param isGroup        Is DB instance group
	 * @param localeId       Locale ID
	 * @param dboLinkType    DB link type between User and Org unit
	 * @param dbr            Reader instance
	 * @param svl            SvLink instance
	 * @param svr            SvReader instance
	 * @return
	 * @throws SvException
	 */
	public ArrayList<String> linkSubOrgUnitsWithUserOrUserGroup(DbDataObject dboUserOrGroup, String externalId,
			boolean isGroup, String localeId, DbDataObject dboLinkType, DbReader dbr, SvLink svl, SvReader svr)
			throws SvException {
		ArrayList<String> result = new ArrayList<>();
		DbDataArray arrSubOrgUnits = dbr.findDataPerSingleFilter(VC.NAME, externalId, DbCompareOperand.LIKE,
				svCONST.OBJECT_TYPE_ORG_UNITS, svr);
		if (!arrSubOrgUnits.getItems().isEmpty()) {
			if (!isGroup) {
				for (DbDataObject dboOrgUnit : arrSubOrgUnits.getItems()) {
					DbDataObject dbLinkObj = dbr.getLinkObject(dboUserOrGroup.getObjectId(), dboOrgUnit.getObjectId(),
							dboLinkType.getObjectId(), svr);
					if (dbLinkObj == null) {
						svl.linkObjects(dboUserOrGroup, dboOrgUnit, VC.POA, null, false, true);
					}
				}
			} else {
				result.add(dboUserOrGroup.getVal(VC.GROUP_NAME) != null
						? I18n.getText(localeId, VC.dala_user_group_name) + dboUserOrGroup.getAsString(VC.GROUP_NAME)
						: VC.NOT_AVAILABLE_NA);
				DbDataObject dboLinkBetweenUserAndUserGroup = SvReader.getLinkType(VC.USER_GROUP,
						svCONST.OBJECT_TYPE_USER, dboUserOrGroup.getObjectType());
				DbDataArray arrayAttachedUsers = svr.getObjectsByLinkedId(dboUserOrGroup.getObjectId(),
						dboUserOrGroup.getObjectType(), dboLinkBetweenUserAndUserGroup, svCONST.OBJECT_TYPE_USER, true,
						null, 0, 0);
				result.add(I18n.getText(localeId, VC.dala_user_group_total_users)
						+ String.valueOf(arrayAttachedUsers.size()));
				if (!arrayAttachedUsers.getItems().isEmpty()) {
					for (DbDataObject dboOrgUnit : arrSubOrgUnits.getItems()) {
						for (DbDataObject dboUser : arrayAttachedUsers.getItems()) {
							DbDataObject dbLinkObj = dbr.getLinkObject(dboUser.getObjectId(), dboOrgUnit.getObjectId(),
									dboLinkType.getObjectId(), svr);
							if (dbLinkObj == null) {
								svl.linkObjects(dboUser, dboOrgUnit, VC.POA, null, false, true);
							}
						}
					}
				}
			}
		}
		return result;
	}

	/**
	 * Method that creates links between user and org units hierarchically
	 * 
	 * @param dboObjectToHandle
	 * @param dboOrgUnit
	 * @param dbLinkType
	 * @param dbr
	 * @param localeId
	 * @param svw
	 * @param svr
	 * @return
	 * @throws Exception
	 */
	public String createLinkBetweenUserAndOrgUnitHierarchically(DbDataObject dboObjectToHandle, DbDataObject dboOrgUnit,
			DbDataObject dbLinkType, DbReader dbr, String localeId, SvWriter svw, SvReader svr) throws Exception {
		String result = I18n.getText(localeId, VC.dala_success_attached_user_to_org_unit);
		DbDataArray arrLinks = new DbDataArray();
		try {
			DbDataObject dboLinkHeadquarter = dbr.getLinkObject(dboObjectToHandle.getObjectId(),
					dboOrgUnit.getObjectId(), dbLinkType.getObjectId(), svr);
			if (dboLinkHeadquarter != null) {
				throw (new SvException(VC.dala_error_user_already_linked_org_units, svr.getInstanceUser()));
			}
			dboLinkHeadquarter = createSvarogLink(dbLinkType.getObjectId(), dboObjectToHandle, dboOrgUnit);
			arrLinks.addDataItem(dboLinkHeadquarter);
			DbDataArray arrRegionOrgUnits = dbr.searchDbObjectsBySingleFilter(svCONST.OBJECT_TYPE_ORG_UNITS,
					VC.PARENT_OU_ID, dboOrgUnit.getObjectId(), svr);
			if (!arrRegionOrgUnits.getItems().isEmpty()) {
				for (DbDataObject dboRegion : arrRegionOrgUnits.getItems()) {
					DbDataObject dboLinkRegion = dbr.getLinkObject(dboObjectToHandle.getObjectId(),
							dboRegion.getObjectId(), dbLinkType.getObjectId(), svr);
					if (dboLinkRegion == null) {
						dboLinkRegion = createSvarogLink(dbLinkType.getObjectId(), dboObjectToHandle, dboRegion);
						arrLinks.addDataItem(dboLinkRegion);
					}
					DbDataArray arrMunicOrgUnits = dbr.searchDbObjectsBySingleFilter(svCONST.OBJECT_TYPE_ORG_UNITS,
							VC.PARENT_OU_ID, dboRegion.getObjectId(), svr);
					if (!arrMunicOrgUnits.getItems().isEmpty()) {
						for (DbDataObject dboMunic : arrMunicOrgUnits.getItems()) {
							DbDataObject dboLinkMunic = dbr.getLinkObject(dboObjectToHandle.getObjectId(),
									dboMunic.getObjectId(), dbLinkType.getObjectId(), svr);
							if (dboLinkMunic == null) {
								dboLinkMunic = createSvarogLink(dbLinkType.getObjectId(), dboObjectToHandle, dboMunic);
								arrLinks.addDataItem(dboLinkMunic);
							}
							DbDataArray arrCommunOrgUnits = dbr.searchDbObjectsBySingleFilter(
									svCONST.OBJECT_TYPE_ORG_UNITS, VC.PARENT_OU_ID, dboMunic.getObjectId(), svr);
							if (!arrCommunOrgUnits.getItems().isEmpty()) {
								for (DbDataObject dboCommun : arrCommunOrgUnits.getItems()) {
									DbDataObject dboLinkCommun = dbr.getLinkObject(dboObjectToHandle.getObjectId(),
											dboCommun.getObjectId(), dbLinkType.getObjectId(), svr);
									if (dboLinkCommun == null) {
										dboLinkCommun = createSvarogLink(dbLinkType.getObjectId(), dboObjectToHandle,
												dboCommun);
										arrLinks.addDataItem(dboLinkCommun);
									}
									DbDataArray arrVillageOrgUnits = dbr.searchDbObjectsBySingleFilter(
											svCONST.OBJECT_TYPE_ORG_UNITS, VC.PARENT_OU_ID, dboCommun.getObjectId(),
											svr);
									if (!arrVillageOrgUnits.getItems().isEmpty()) {
										for (DbDataObject dboVillage : arrVillageOrgUnits.getItems()) {
											DbDataObject dboLinkVillage = dbr.getLinkObject(
													dboObjectToHandle.getObjectId(), dboVillage.getObjectId(),
													dbLinkType.getObjectId(), svr);
											if (dboLinkVillage == null) {
												dboLinkVillage = createSvarogLink(dbLinkType.getObjectId(),
														dboObjectToHandle, dboVillage);
												arrLinks.addDataItem(dboLinkVillage);
											}
										}
									}
								}
							}
						}
					}
					if (!arrLinks.getItems().isEmpty()) {
						svw.saveObject(arrLinks, true, true);
						arrLinks = new DbDataArray();
					}
				}
			}
		} catch (SvException e) {
			result = I18n.getText(localeId, e.getLabelCode());
		}
		return result;
	}

	/**
	 * Method that deletes a specified link
	 * 
	 * 
	 * @param obj1
	 * @param obj2
	 * @param linkType
	 * @param svr
	 * @param svw
	 * @throws SvException
	 */
	public void linkDelete(DbDataObject obj1, DbDataObject obj2, String linkType, SvReader svr, SvWriter svw)
			throws SvException {
		DbDataObject dblt = SvLink.getLinkType(linkType, obj1.getObjectType(), obj2.getObjectType());
		DbSearchExpression exp = new DbSearchExpression();
		exp.addDbSearchItem(new DbSearchCriterion(VC.LINK_TYPE_ID, DbCompareOperand.EQUAL, dblt.getObjectId()));
		exp.addDbSearchItem(new DbSearchCriterion(VC.LINK_OBJ_ID_1, DbCompareOperand.EQUAL, obj1.getObjectId()))
				.addDbSearchItem(new DbSearchCriterion(VC.LINK_OBJ_ID_2, DbCompareOperand.EQUAL, obj2.getObjectId()));
		DbDataArray links = svr.getObjects(exp, svCONST.OBJECT_TYPE_LINK, null, 0, 0);
		if (!links.getItems().isEmpty()) {
			DbDataObject lnk = links.get(0);
			svw.deleteObject(lnk);
		} else
			throw (new SvException(VC.dala_error_user_not_member_of_org_unit, svr.getInstanceUser(), obj1, obj2));
	}

	/**
	 * Method that removes the SVAROG_LINK between SVAROG_USER and SVAROG_ORG_UNIT
	 * hierarchically
	 * 
	 * @param dboObjectToHandle
	 * @param dboOrgUnit
	 * @param dbLinkType
	 * @param dbr
	 * @param localeId
	 * @param svw
	 * @param svr
	 * @return
	 * @throws Exception
	 */
	public String removeLinkBetweenUserAndOrgUnitHierarchically(DbDataObject dboObjectToHandle, DbDataObject dboOrgUnit,
			DbDataObject dbLinkType, DbReader dbr, String localeId, SvWriter svw, SvReader svr) throws Exception {
		String result = I18n.getText(localeId, VC.dala_success_detach_user_to_org_unit);
		try {
			DbDataObject dboLinkHeadquarter = dbr.getLinkObject(dboObjectToHandle.getObjectId(),
					dboOrgUnit.getObjectId(), dbLinkType.getObjectId(), svr);
			if (dboLinkHeadquarter == null) {
				throw (new SvException(VC.dala_error_user_not_linked_to_headquarter_unit, svr.getInstanceUser()));
			}
			svw.deleteObject(dboLinkHeadquarter, false);
			DbDataArray arrRegionOrgUnits = dbr.searchDbObjectsBySingleFilter(svCONST.OBJECT_TYPE_ORG_UNITS,
					VC.PARENT_OU_ID, dboOrgUnit.getObjectId(), svr);
			if (!arrRegionOrgUnits.getItems().isEmpty()) {
				for (DbDataObject dboRegion : arrRegionOrgUnits.getItems()) {
					DbDataObject dboLinkRegion = dbr.getLinkObject(dboObjectToHandle.getObjectId(),
							dboRegion.getObjectId(), dbLinkType.getObjectId(), svr);
					if (dboLinkRegion != null) {
						svw.deleteObject(dboLinkRegion, false);
					}
					DbDataArray arrMunicOrgUnits = dbr.searchDbObjectsBySingleFilter(svCONST.OBJECT_TYPE_ORG_UNITS,
							VC.PARENT_OU_ID, dboRegion.getObjectId(), svr);
					if (!arrMunicOrgUnits.getItems().isEmpty()) {
						for (DbDataObject dboMunic : arrMunicOrgUnits.getItems()) {
							DbDataObject dboLinkMunic = dbr.getLinkObject(dboObjectToHandle.getObjectId(),
									dboMunic.getObjectId(), dbLinkType.getObjectId(), svr);
							if (dboLinkMunic != null) {
								svw.deleteObject(dboLinkMunic, false);
							}
							DbDataArray arrCommunOrgUnits = dbr.searchDbObjectsBySingleFilter(
									svCONST.OBJECT_TYPE_ORG_UNITS, VC.PARENT_OU_ID, dboMunic.getObjectId(), svr);
							if (!arrCommunOrgUnits.getItems().isEmpty()) {
								for (DbDataObject dboCommun : arrCommunOrgUnits.getItems()) {
									DbDataObject dboLinkCommun = dbr.getLinkObject(dboObjectToHandle.getObjectId(),
											dboCommun.getObjectId(), dbLinkType.getObjectId(), svr);
									if (dboLinkCommun != null) {
										svw.deleteObject(dboLinkCommun, false);
									}
									DbDataArray arrVillageOrgUnits = dbr.searchDbObjectsBySingleFilter(
											svCONST.OBJECT_TYPE_ORG_UNITS, VC.PARENT_OU_ID, dboCommun.getObjectId(),
											svr);
									if (!arrVillageOrgUnits.getItems().isEmpty()) {
										for (DbDataObject dboVillage : arrVillageOrgUnits.getItems()) {
											DbDataObject dboLinkVillage = dbr.getLinkObject(
													dboObjectToHandle.getObjectId(), dboVillage.getObjectId(),
													dbLinkType.getObjectId(), svr);
											if (dboLinkVillage != null) {
												svw.deleteObject(dboLinkVillage, false);

											}
										}
									}
								}
							}
						}
					}
					svw.dbCommit();
				}
			}
		} catch (SvException e) {
			result = I18n.getText(localeId, e.getLabelCode());
		}
		return result;
	}

	/**
	 * Edit existing user
	 * 
	 * @param formVals
	 * @param dbr
	 * @param svr
	 * @param svw
	 * @return
	 * @throws SvException
	 */
	public String editUser(MultivaluedMap<String, String> formVals, DbReader dbr, SvReader svr, SvWriter svw)
			throws SvException {
		String result = VC.dala_success_edit_user;
		DbDataObject instanceUser = svr.getInstanceUser();
		if (formVals.get(VC.OBJECT_ID) == null || formVals.get(VC.FIRST_NAME) == null
				|| formVals.get(VC.LAST_NAME) == null || formVals.get(VC.E_MAIL) == null) {
			throw (new SvException(VC.dala_error_null_data, instanceUser));
		}
		Long objectId = Long.parseLong(formVals.get(VC.OBJECT_ID).get(0));
		String firstName = formVals.get(VC.FIRST_NAME).get(0).toString();
		String lastName = formVals.get(VC.LAST_NAME).get(0).toString();
		String userEmail = formVals.get(VC.E_MAIL).get(0).toString();
		String userName = firstName.trim().substring(0, 1).toUpperCase() + VC.DOT + lastName.trim().toUpperCase();
		DbDataObject userToEdit = svr.getObjectById(objectId, svCONST.OBJECT_TYPE_USER, null);
		DbDataObject dboUserWithUserName = dbr.searchDbObjectBySingleFilter(svCONST.OBJECT_TYPE_USER, VC.USER_NAME,
				userName, svr);
		if (dboUserWithUserName != null && !objectId.equals(dboUserWithUserName.getObjectId())) {
			throw (new SvException(VC.dala_error_user_exists, instanceUser));
		}
		String pin = VC.EMPTY_STRING;
		if (formVals.get(VC.PIN) != null) {
			pin = formVals.get(VC.PIN).get(0).toString();
		}
		if (!userToEdit.getVal(VC.FIRST_NAME).toString().equals(firstName)) {
			userToEdit.setVal(VC.FIRST_NAME, firstName);
		}
		if (!userToEdit.getVal(VC.LAST_NAME).toString().equals(lastName)) {
			userToEdit.setVal(VC.LAST_NAME, lastName);
		}
		if (!userToEdit.getVal(VC.USER_NAME).toString().equals(userName)) {
			userToEdit.setVal(VC.USER_NAME, userName);
		}
		if (!userToEdit.getVal(VC.E_MAIL).toString().equals(userEmail)) {
			userToEdit.setVal(VC.E_MAIL, userEmail);
		}
		if (!userToEdit.getVal(VC.PIN).toString().equals(pin)) {
			userToEdit.setVal(VC.PIN, pin);
		}
		if (userToEdit.getIsDirty()) {
			svw.saveObject(userToEdit);
		}
		return result;
	}

	/**
	 * Method for creating new user
	 * 
	 * @param jsonData
	 * @param sessionId
	 */
	public String createUser(MultivaluedMap<String, String> formVals, String sessionId) {
		String result = VC.dala_success_create_user;
		String userFirstName = VC.EMPTY_STRING;
		String userLastName = VC.EMPTY_STRING;
		String userEmail = VC.EMPTY_STRING;
		String userPin = VC.EMPTY_STRING;
		String userPassword = VC.EMPTY_STRING;
		String repeatPassword = VC.EMPTY_STRING;
		String userName = VC.EMPTY_STRING;
		DbDataObject dboUser = null;
		DbDataObject dboGroup = null;
		UserManager um = new UserManager();
		ArrayList<String> mandatoryPermissions = new ArrayList<String>();
		try (SvReader svr = new SvReader(sessionId);
				SvWriter svw = new SvWriter(svr);
				SvSecurity svs = new SvSecurity(svw);) {
			if (formVals.get(VC.FIRST_NAME) == null || formVals.get(VC.LAST_NAME) == null
					|| formVals.get(VC.E_MAIL) == null || formVals.get(VC.PASSWORD_HASH) == null
					|| formVals.get(VC.CONFIRM_PASSWORD_HASH) == null) {
				throw (new SvException(VC.dala_error_null_data, svr.getInstanceUser()));
			}
			userFirstName = formVals.get(VC.FIRST_NAME).get(0).toString().toUpperCase();
			userLastName = formVals.get(VC.LAST_NAME).get(0).toString().toUpperCase();
			userEmail = formVals.get(VC.E_MAIL).get(0).toString();
			if (formVals.get(VC.PIN) != null) {
				userPin = formVals.get(VC.PIN).get(0).toString();
			}
			userPassword = formVals.get(VC.PASSWORD_HASH).get(0).toString();
			repeatPassword = formVals.get(VC.CONFIRM_PASSWORD_HASH).get(0).toString();
			if (!userPassword.equals(repeatPassword)) {
				throw (new SvException(VC.dala_error_passwords_not_match, svr.getInstanceUser()));
			}
			userName = userFirstName.trim().substring(0, 1).toUpperCase() + VC.DOT + userLastName.trim().toUpperCase();
			dboUser = createDefaultTestUserWithSingleEncription(userName, userFirstName, userLastName, userEmail,
					userPin, userPassword.toUpperCase(), svr);
			dboGroup = um.searchUserGroupInDb(svCONST.OBJECT_TYPE_GROUP, VC.USERS, VC.USERS, svr);
			svw.saveObject(dboUser);
			svs.addUserToGroup(dboUser, dboGroup, true);
			mandatoryPermissions.add("card.dala_access");
			setSidPermission(true, dboUser.getVal(VC.USER_NAME).toString(), svCONST.OBJECT_TYPE_USER,
					mandatoryPermissions, VC.GRANT, svr, svs);
		} catch (SvException sve) {
			result = sve.getLabelCode();
			log4j.error(sve.getFormattedMessage(), sve);
		}
		return result;
	}
}
