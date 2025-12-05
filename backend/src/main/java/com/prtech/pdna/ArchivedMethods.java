package com.prtech.pdna;

/**
 * Class that contains methods that were used in the past.
 * 
 *
 */
public class ArchivedMethods {
	/*
	 * Archived on 26.12.2024
	 * 
	 * @Path("/getReportingCalculations/{sessionId}")
	 * 
	 * @POST
	 * 
	 * @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	 * 
	 * @Produces("application/json") public Response
	 * getReportingCalculations(@PathParam("sessionId") String sessionId,
	 * MultivaluedMap<String, String> formVals, @Context HttpServletRequest
	 * httpRequest) { ResponseHandler jrh = new ResponseHandler(); DbReader dbr =
	 * null; JsonArray jArr = new JsonArray(); try (SvReader svr = new
	 * SvReader(sessionId);) { dbr = new DbReader(); JsonObject searchObj = new
	 * JsonObject();
	 * 
	 * if (formVals != null) { for (Entry<String, List<String>> entry :
	 * formVals.entrySet()) { if (entry.getKey() != null &&
	 * !entry.getKey().isEmpty()) { if (!entry.getValue().isEmpty()) {
	 * searchObj.addProperty(entry.getKey(), entry.getValue().get(0));
	 * 
	 * } } } } jArr = dbr.generateCalculationObjectByMultipleCriteria(searchObj,
	 * svr); jrh.create(MessageType.SUCCESS,
	 * I18n.getText(VC.dala_success_get_calculations),
	 * I18n.getText(VC.dala_success_get_calculations), jArr);
	 * 
	 * } catch (Exception e) { return handleException(e, jrh,
	 * VC.dala_error_get_calculations); } return
	 * Response.status(200).entity(jrh.getAll().toString()).build(); }
	 */
	/*
	 * Archived on 26/12/2024 public JsonArray
	 * generateCalculationObjectByMultipleCriteria(JsonObject searchData, SvReader
	 * svr) throws SvException { JsonObject jObj = new JsonObject(); JsonArray jArr
	 * = new JsonArray(); DbSearchExpression expDal = new DbSearchExpression();
	 * DbQueryExpression dqe = new DbQueryExpression(); String dal_by =
	 * VC.codeValue_3; Long searchClaim = 0L; Long searchEntity = 0L; Long
	 * searchDisaster = 0L;
	 * 
	 * if (searchData.has(VC.DISASTER_CLAIM_ID)) { searchClaim =
	 * searchData.get(VC.DISASTER_CLAIM_ID).getAsLong(); } if
	 * (searchData.has(VC.DISASTER_ID)) { searchDisaster =
	 * searchData.get(VC.DISASTER_ID).getAsLong(); } if
	 * (searchData.has(VC.ENTITY_ID)) { searchEntity =
	 * searchData.get(VC.ENTITY_ID).getAsLong(); } if (searchData.has(VC.SUBSECTOR))
	 * { expDal.addDbSearchItem(new DbSearchCriterion(VC.SUBSECTOR,
	 * DbCompareOperand.EQUAL, searchData.get(VC.SUBSECTOR).getAsString())); } if
	 * ((searchClaim == 0L && searchEntity == 0L) ||
	 * searchData.getAsJsonObject().toString().equals(VC.EMPTY_OBJECT_STRING)) {
	 * dal_by = VC.codeValue_7; }
	 * 
	 * expDal.addDbSearchItem(new DbSearchCriterion(VC.DAL_BY,
	 * DbCompareOperand.EQUAL, dal_by));
	 * 
	 * DbDataObject dbtDal = SvCore.getDbt(SvReader.getTypeIdByName(VC.DAL));
	 * DbDataObject dbtClaim =
	 * SvCore.getDbt(SvReader.getTypeIdByName(VC.DISASTER_CLAIM)); DbDataObject
	 * dbtDisaster = SvCore.getDbt(SvReader.getTypeIdByName(VC.DISASTER));
	 * DbDataObject dbtLink = SvReader.getDbt(svCONST.OBJECT_TYPE_LINK);
	 * 
	 * // TBL0 DbQueryObject dqoDal = new DbQueryObject(dbtDal, expDal,
	 * DbJoinType.INNER, null, LinkType.CUSTOM_FREETEXT, null, null);
	 * dqoDal.setCustomFreeTextJoin(" on tbl0.DISASTER_ID = tbl1.OBJECT_ID ");
	 * dqe.addItem(dqoDal); // TBL1 DbSearchCriterion critDisaster = null;
	 * DbSearchExpression expDisaster = new DbSearchExpression(); if (searchDisaster
	 * != 0L) { critDisaster = new DbSearchCriterion(VC.OBJECT_ID,
	 * DbCompareOperand.EQUAL, searchDisaster);
	 * expDisaster.addDbSearchItem(critDisaster); } if (searchData.has(VC.YEAR)) {
	 * critDisaster = new DbSearchCriterion(VC.YEAR, DbCompareOperand.EQUAL,
	 * searchData.get(VC.YEAR).getAsString());
	 * expDisaster.addDbSearchItem(critDisaster); } DbQueryObject dqoDisaster = new
	 * DbQueryObject(dbtDisaster, null, DbJoinType.INNER, null,
	 * LinkType.CUSTOM_FREETEXT, null, null); if (!Objects.isNull(critDisaster)) {
	 * dqoDisaster = new DbQueryObject(dbtDisaster, expDisaster, DbJoinType.INNER,
	 * null, LinkType.CUSTOM_FREETEXT, null, null); } // TBL2 if
	 * (dal_by.equals(VC.codeValue_3)) { dqoDisaster.
	 * setCustomFreeTextJoin(" on tbl0.DISASTER_CLAIM_ID = tbl2.OBJECT_ID ");
	 * dqe.addItem(dqoDisaster); DbSearchCriterion critClaim = null; if (searchClaim
	 * != 0L) { critClaim = new DbSearchCriterion(VC.OBJECT_ID,
	 * DbCompareOperand.EQUAL, searchClaim); } DbQueryObject dqoClaim = new
	 * DbQueryObject(dbtClaim, critClaim, DbJoinType.INNER, null, null, null, null);
	 * if (searchEntity != 0L) { dqoClaim = new DbQueryObject(dbtClaim, critClaim,
	 * DbJoinType.INNER, null, LinkType.CUSTOM_FREETEXT, null, null); dqoClaim.
	 * setCustomFreeTextJoin(" on tbl0.DISASTER_CLAIM_ID = tbl3.LINK_OBJ_ID_2 ");
	 * dqe.addItem(dqoClaim); // TBL3 DbSearchExpression expLink = new
	 * DbSearchExpression(); DbSearchCriterion critLink1 = new
	 * DbSearchCriterion(VC.LINK_OBJ_ID_1, DbCompareOperand.EQUAL, searchEntity);
	 * DbSearchCriterion critLink2 = new DbSearchCriterion(VC.LINK_TYPE_ID,
	 * DbCompareOperand.EQUAL, findLinkTypeId(VC.ENTITY_DISASTER_CLAIM, svr));
	 * expLink.addDbSearchItem(critLink1).addDbSearchItem(critLink2); DbQueryObject
	 * dqoLink = new DbQueryObject(dbtLink, expLink, DbJoinType.INNER, null, null,
	 * null, null); dqe.addItem(dqoLink); } else { dqe.addItem(dqoClaim); } } else {
	 * dqoDisaster.setLinkToNextType(null); dqe.addItem(dqoDisaster); }
	 * 
	 * DbDataArray result = svr.getObjects(dqe, null, null); for (DbDataObject dbo :
	 * result.getItems()) { jObj = new JsonObject();
	 * jObj.addProperty("DAL.LCU_TOTAL_DAMAGE",
	 * Double.valueOf(dbo.getVal("TBL0_LCU_TOTAL_DAMAGE").toString()));
	 * jObj.addProperty("DAL.LCU_TOTAL_LOSS",
	 * Double.valueOf(dbo.getVal("TBL0_LCU_TOTAL_LOSS").toString())); if
	 * (!Objects.isNull(dbo.getVal("TBL0_REGION"))) { jObj.addProperty("DAL.REGION",
	 * findLabelNameByCode(dbo.getVal("TBL0_REGION").toString(), VC.REGION, svr)); }
	 * jObj.addProperty("DAL.SUBSECTOR", dbo.getVal("TBL0_SUBSECTOR").toString());
	 * jObj.addProperty("DAL.TYPE", dbo.getVal("TBL1_TYPE").toString());
	 * jObj.addProperty("DAL.TYPE_CODELIST",
	 * dbo.getVal("TBL1_TYPE_CODELIST").toString());
	 * jObj.addProperty("DAL.DATE_FROM", dbo.getVal("TBL1_DATE_FROM").toString());
	 * jObj.addProperty("DAL.DATE_TO", dbo.getVal("TBL1_DATE_TO").toString());
	 * jArr.add(jObj); }
	 * 
	 * return jArr; }
	 */
	/*
	 * Archived on 22/11/2024
	 *
	 * @Path("/getCalculationsForAssetClaim/{sessionId}/{assetClaimObjId}")
	 * 
	 * @POST
	 * 
	 * @Deprecated
	 * 
	 * @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	 * 
	 * @Produces("application/json") public Response
	 * getCalculationsForAssetClaim(@PathParam("sessionId") String sessionId,
	 * 
	 * @PathParam("assetClaimObjId") long assetClaimObjId, MultivaluedMap<String,
	 * String> formVals,
	 * 
	 * @Context HttpServletRequest httpRequest) { ResponseHandler jrh = new
	 * ResponseHandler(); DbWriter dbw = null; DbReader dbr = null; DbDataObject
	 * assetClaim = null; DbDataArray calculations = new DbDataArray(); DbDataObject
	 * calculation = new DbDataObject(); JsonArray jArry = new JsonArray();
	 * JsonObject jObj = new JsonObject(); String locale = VC.EMPTY_STRING; try
	 * (SvReader svr = new SvReader(sessionId);) { dbw = new DbWriter(); dbr = new
	 * DbReader(); locale = assetClaim = svr.getObjectById(assetClaimObjId,
	 * SvReader.getTypeIdByName(VC.ASSET_CLAIM), null); calculations =
	 * svr.getObjectsByParentId(assetClaim.getObjectId(),
	 * SvReader.getTypeIdByName(VC.CLAIM_CALCULATION), null); if
	 * (calculations.size() == 1) { calculation = calculations.get(0); jObj =
	 * dbw.generateAssetClaimJsonObject(calculation, assetClaim, dbr, svr);
	 * jArry.add(jObj.getAsJsonObject()); } jrh.create(MessageType.SUCCESS,
	 * I18n.getText(VC.dala_success_get_calculations),
	 * I18n.getText(VC.dala_success_get_calculations), jArry); } catch (Exception e)
	 * { return handleException(e, jrh, VC.dala_error_get_calculations); } return
	 * Response.status(200).entity(jrh.getAll().toString()).build(); } /* Archived
	 * on 21/11/2024
	 *
	 * public DbDataArray findDALCalculationsByYear(String year, SvReader svr)
	 * throws SvException { boolean doSearch = false; DbDataArray dba = new
	 * DbDataArray(); DbSearchExpression srchExpr = new DbSearchExpression();
	 * 
	 * List<String> disastersIds = new ArrayList<>(); DbDataArray disasters =
	 * searchForObjects(SvReader.getTypeIdByName(VC.DISASTER), VC.YEAR, year, svr);
	 * 
	 * if (!disasters.isEmpty()) { for (DbDataObject disaster :
	 * disasters.getItems()) { disastersIds.add(disaster.getObjectId().toString());
	 * DbSearchCriterion crit2 = new DbSearchCriterion(VC.DISASTER_ID,
	 * DbCompareOperand.EQUAL, disaster.getObjectId());
	 * crit2.setNextCritOperand(DbLogicOperand.OR.toString());
	 * srchExpr.addDbSearchItem(crit2); doSearch = true; } if (doSearch) { dba =
	 * svr.getObjects(srchExpr, SvReader.getTypeIdByName(VC.DAL), null, 0, 0); } }
	 * 
	 * return dba; } /* Archived on 21/11/2024
	 *
	 * public JsonObject generateDALJObject(DbDataObject calc, boolean isTotalCalc,
	 * DbReader dbr, SvReader svr) throws SvException { JsonObject obj = new
	 * JsonObject(); if (!isTotalCalc) { String subsector =
	 * dbr.findLabelNameByCode(calc.getVal(VC.SUBSECTOR).toString(),
	 * VC.SUBSECTOR_CODELIST, svr); obj.addProperty(VC.REGION, subsector); } else {
	 * obj.addProperty(VC.REGION, VC.LCU_TOTAL); }
	 * 
	 * obj.addProperty(VC.LCU_TOTAL_LOSS,
	 * calc.getVal(VC.LCU_TOTAL_LOSS).toString());
	 * obj.addProperty(VC.LCU_TOTAL_DAMAGE,
	 * calc.getVal(VC.LCU_TOTAL_DAMAGE).toString()); return obj; } /* Archived on
	 * 21/11/2024
	 *
	 * @Path("/getDALCalculations/{sessionId}/{disasterClaimObjId}")
	 * 
	 * @POST
	 * 
	 * @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	 * 
	 * @Produces("application/json") public Response
	 * getDALCalculations(@PathParam("sessionId") String sessionId,
	 * 
	 * @PathParam("disasterClaimObjId") long disasterClaimObjId, @Context
	 * HttpServletRequest httpRequest) { ResponseHandler jrh = new
	 * ResponseHandler(); DbReader dbr = null; DbWriter dbw = null; List<Long> ids =
	 * new ArrayList<>(); JsonArray jArry = new JsonArray(); JsonObject jObj = new
	 * JsonObject(); try (SvReader svr = new SvReader(sessionId);) { dbw = new
	 * DbWriter(); dbr = new DbReader(); DbDataArray dalCalcs3 = new DbDataArray();
	 * 
	 * DbDataObject disasterClaim = svr.getObjectById(disasterClaimObjId,
	 * SvReader.getTypeIdByName(VC.DISASTER_CLAIM), null); DbDataObject dstr =
	 * svr.getObjectById((Long) disasterClaim.getVal(VC.DISASTER_ID),
	 * SvReader.getTypeIdByName(VC.DISASTER), null);
	 * 
	 * dalCalcs3 = dbr.findDALCalculationArray(VC.codeValue_3, dstr.getObjectId(),
	 * null, disasterClaimObjId, null, null, svr);
	 * 
	 * boolean isTotalCalc = false; if (!dalCalcs3.isEmpty()) { for (DbDataObject
	 * calc : dalCalcs3.getItems()) { ids.add(calc.getObjectId()); jObj =
	 * dbw.generateDALJObject(calc, isTotalCalc, dbr, svr);
	 * jArry.add(jObj.getAsJsonObject());
	 * 
	 * } }
	 * 
	 * jrh.create(MessageType.SUCCESS,
	 * I18n.getText(VC.dala_success_get_calculations),
	 * I18n.getText(VC.dala_success_get_calculations), jArry); } catch (Exception e)
	 * { return handleException(e, jrh, VC.dala_error_get_calculations); } return
	 * Response.status(200).entity(jrh.getAll().toString()).build(); } /*
	 * 
	 * Archived on 21/11/2024
	 * 
	 * @Path("/calcDAL/{sessionId}/{year}/{disasterClaimObjId}")
	 * 
	 * @POST
	 * 
	 * @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	 * 
	 * @Produces("application/json") // DC:object id & all AC:objIds public Response
	 * calcDAL(@PathParam("sessionId") String sessionId, @PathParam("year") String
	 * year,
	 * 
	 * @PathParam("disasterClaimObjId") long disasterClaimObjId, @Context
	 * HttpServletRequest httpRequest) { ResponseHandler jrh = new
	 * ResponseHandler(); DbReader dbr = null; DbWriter dbw = null; DbDataArray
	 * disasters = null; DbDataArray disasterClaims = null; DbDataArray assetClaims
	 * = null; DbDataObject disasterClaim = null; DbDataObject disaster = null;
	 * List<Long> disasterIds = new ArrayList<>(); jrh.create(MessageType.SUCCESS,
	 * I18n.getText(VC.dala_success_valuate), I18n.getText(VC.dala_success_valuate),
	 * new JsonObject()); try (SvReader svr = new SvReader(sessionId); SvWriter svw
	 * = new SvWriter(svr);) { dbr = new DbReader(); dbw = new DbWriter(); disasters
	 * = new DbDataArray(); disasterClaims = new DbDataArray(); assetClaims = new
	 * DbDataArray(); String yearDate = VC.EMPTY_STRING; // 1. Find all disasters
	 * happened in the given year if (year.equals(VC.codeValue_0)) { disasterClaim =
	 * svr.getObjectById(disasterClaimObjId,
	 * SvReader.getTypeIdByName(VC.DISASTER_CLAIM), null); disaster =
	 * svr.getObjectById(disasterClaim.getParentId(),
	 * SvReader.getTypeIdByName(VC.DISASTER), null); yearDate =
	 * disaster.getVal(VC.YEAR).toString(); } else { yearDate = year; } disasters =
	 * dbr.searchForObjects(SvReader.getTypeIdByName(VC.DISASTER), VC.YEAR,
	 * yearDate, svr); if (!disasters.isEmpty()) { for (DbDataObject disasterObj :
	 * disasters.getItems()) { disasterClaims =
	 * svr.getObjectsByParentId(disasterObj.getObjectId(),
	 * SvReader.getTypeIdByName(VC.DISASTER_CLAIM), null); if
	 * (!disasterClaims.isEmpty()) { for (DbDataObject disasterClaimObj :
	 * disasterClaims.getItems()) { assetClaims =
	 * svr.getObjectsByParentId(disasterClaimObj.getObjectId(),
	 * SvReader.getTypeIdByName(VC.ASSET_CLAIM), null); if (!assetClaims.isEmpty())
	 * { for (DbDataObject assetClaim : assetClaims.getItems()) { boolean
	 * isNewDALObject = false; DbDataObject dalAC =
	 * dbr.findDALCalculationObject(VC.codeValue_1, null, assetClaim.getObjectId(),
	 * null, null, null, svr); if (dalAC == null) { dalAC =
	 * DAL.setBasicValues(VC.codeValue_1, assetClaim, disasterClaimObj, disasterObj,
	 * svr); isNewDALObject = true; } new DAL().calculateOnLevelAsset(dalAC,
	 * isNewDALObject, dbr, svr, svw); } } } } } }
	 * 
	 * DbDataArray allDALCalc = dbr.findDALCalculationsByYear(yearDate, svr);
	 * DbDataArray allDALCalcLevel1 = new DbDataArray(); DbDataArray
	 * allDALCalcLevel3 = new DbDataArray(); if (!allDALCalc.isEmpty()) { for
	 * (DbDataObject dalCalc : allDALCalc.getItems()) { if
	 * (!Objects.isNull(dalCalc.getVal(VC.DISASTER_ID))) { if
	 * (!disasterIds.contains(dalCalc.getVal(VC.DISASTER_ID))) {
	 * disasterIds.add(Long.valueOf(dalCalc.getVal(VC.DISASTER_ID).toString())); }
	 * if (dalCalc.getVal(VC.DAL_BY).equals(VC.codeValue_1)) {
	 * allDALCalcLevel1.addDataItem(dalCalc); } else if
	 * (dalCalc.getVal(VC.DAL_BY).equals(VC.codeValue_3)) {
	 * allDALCalcLevel3.addDataItem(dalCalc); } } } new
	 * DAL().calculateByDisasterAndSubsectorOnLevelDisaster(allDALCalcLevel1,
	 * disasterIds, dbr, dbw, svr, svw); new
	 * DAL().calculateTotalByDisasterClaimRegions(allDALCalcLevel3, disasterIds,
	 * dbr, dbw, svr, svw); }
	 * 
	 * } catch (Exception e) { return handleException(e, jrh,
	 * VC.dala_error_valuate); } return
	 * Response.status(200).entity(jrh.getAll().toString()).build(); } /* Archived
	 * on 01/04/2024 Traker : https://gitlab.prtech.mk/pdna/pdna/-/issues/99 private
	 * JsonArray createJsonOfDisasterCoordinates(Long objectId, SvReader svr) throws
	 * SvException { DbReader dbr = new DbReader(); JsonArray jArry = new
	 * JsonArray(); JsonObject objData = new JsonObject(); JsonObject objMain = new
	 * JsonObject();
	 * 
	 * DbDataObject disaster = svr.getObjectById(objectId,
	 * SvReader.getTypeIdByName(VC.DISASTER), null); if (disaster != null) {
	 * DbDataArray claims = dbr.getObjectsByDenotmField(VC.DISASTER_CLAIM,
	 * VC.DISASTER_ID, disaster.getObjectId(), svr);
	 * 
	 * for (DbDataObject claim : claims.getItems()) { if
	 * (!Objects.isNull(claim.getVal(VC.LOCATION_OBJ_ID))) { DbDataObject
	 * claimLocation = svr.getObjectById(
	 * Long.valueOf(claim.getVal(VC.LOCATION_OBJ_ID).toString()),
	 * SvReader.getTypeIdByName(VC.LOCATION), null); if (claimLocation != null) { if
	 * (!Objects.isNull(claimLocation.getVal(VC.LATITUDE)) &&
	 * !Objects.isNull(claimLocation.getVal(VC.LONGITUDE))) { if
	 * (!claimLocation.getVal(VC.LATITUDE).toString().equals("0.0000") &&
	 * !claimLocation.getVal(VC.LONGITUDE).toString().equals("0.0000")) { if
	 * (!isDuplicateLocation(objMain, claimLocation.getObjectId())) {
	 * objData.addProperty(VC.LOCATION, disaster.getVal(VC.LOCATION).toString());
	 * objData.addProperty(VC.LATITUDE,
	 * claimLocation.getVal(VC.LATITUDE).toString());
	 * objData.addProperty(VC.LONGITUDE,
	 * claimLocation.getVal(VC.LONGITUDE).toString());
	 * objData.addProperty(VC.TOTAL_CLAIMS, "1"); objData.addProperty(VC.TOTAL_COST,
	 * dbr.getDisasterClaimTotalCost(claim, svr));
	 * objMain.add(claimLocation.getObjectId().toString(), objData); objData = new
	 * JsonObject(); } else { JsonObject objDataNew = (JsonObject) objMain
	 * .get(claimLocation.getObjectId().toString()); int totalClaims =
	 * objDataNew.get(VC.TOTAL_CLAIMS).getAsInt();
	 * objDataNew.addProperty(VC.TOTAL_CLAIMS, totalClaims + 1); BigDecimal
	 * totalCost = new BigDecimal(objDataNew.get(VC.TOTAL_COST).getAsString());
	 * objDataNew.addProperty(VC.TOTAL_COST,
	 * totalCost.add(dbr.getDisasterClaimTotalCost(claim, svr)));
	 * objMain.add(claimLocation.getObjectId().toString(), objData); objData = new
	 * JsonObject(); } } } } } } DbDataObject disasterLocation = svr.getObjectById(
	 * Long.valueOf(disaster.getVal(VC.LOCATION_OBJ_ID).toString()),
	 * SvReader.getTypeIdByName(VC.LOCATION), null); if (disasterLocation != null) {
	 * if (!Objects.isNull(disasterLocation.getVal(VC.LATITUDE)) &&
	 * !Objects.isNull(disasterLocation.getVal(VC.LONGITUDE))) { if
	 * (!isDuplicateLocation(objMain, disasterLocation.getObjectId())) {
	 * objData.addProperty(VC.LATITUDE,
	 * disasterLocation.getVal(VC.LATITUDE).toString());
	 * objData.addProperty(VC.LONGITUDE,
	 * disasterLocation.getVal(VC.LONGITUDE).toString()); } } } }
	 * 
	 * jArry.add(objMain); return jArry; }
	 */

	/*
	 * Archived on 10/09/2024
	 * 
	 * @param obj
	 * 
	 * @param assetType
	 * 
	 * @return
	 * 
	 * static DbDataObject setValues(DbDataObject obj, DbDataObject assetType) {
	 * obj.setVal(VC.SUBSECTOR, assetType.getVal(VC.SUBSECTOR));
	 * obj.setVal(VC.CATEGORY, assetType.getVal(VC.CATEGORY));
	 * obj.setVal(VC.ADDITIONAL, assetType.getVal(VC.ADDITIONAL));
	 * obj.setVal(VC.TYPE, assetType.getVal(VC.TYPE)); obj.setVal(VC.ASSET_NAME,
	 * assetType.getVal(VC.ASSET_NAME)); obj.setVal(VC.UNIT,
	 * assetType.getVal(VC.UNIT)); obj.setVal(VC.REPLACEMENT_COST_UNIT,
	 * Float.parseFloat(assetType.getVal(VC.REPLACEMENT_COST_UNIT).toString()));
	 * obj.setVal(VC.CURRENCY, assetType.getVal(VC.CURRENCY));
	 * obj.setVal(VC.STD_INCOME_PER_UNIT,
	 * Float.parseFloat(assetType.getVal(VC.STD_INCOME_PER_UNIT).toString()));
	 * obj.setVal(VC.EXPECTED_YIELD,
	 * Float.parseFloat(assetType.getVal(VC.EXPECTED_YIELD).toString()));
	 * obj.setVal(VC.ESTIMATED_PRICE,
	 * Float.parseFloat(assetType.getVal(VC.ESTIMATED_PRICE).toString()));
	 * obj.setVal(VC.STANDARD_RECOVERY,
	 * Float.parseFloat(assetType.getVal(VC.STANDARD_RECOVERY).toString()));
	 * obj.setVal(VC.CATCH_PER_DAY,
	 * Float.parseFloat(assetType.getVal(VC.CATCH_PER_DAY).toString()));
	 * obj.setVal(VC.TIME_UNIT, assetType.getVal(VC.TIME_UNIT).toString());
	 * obj.setVal(VC.NOTE, assetType.getVal(VC.NOTE)); //
	 * obj.setVal(VC.COMMERCIAL_TYPE, assetType.getVal(VC.COMMERCIAL_TYPE)); return
	 * obj; }
	 */
	/*
	 * Archived on 13/09/2024
	 * 
	 * public String attachUserOrUserGroupToOrgUnit(String orgUnitId, JsonArray
	 * jsonData, String sessionId) throws Exception { String result =
	 * VC.dala_error_user_to_org_unit_attached; DbReader dbr = null; DbWriter dbw =
	 * null; ArrayList<String> userGroupInformation = null; try (SvReader svr = new
	 * SvReader(sessionId); SvWriter svw = new SvWriter(svr); SvLink svl = new
	 * SvLink(svw)) { dbr = new DbReader(); dbw = new DbWriter(); String localeId =
	 * svr.getUserLocaleId(svr.getInstanceUser()); userGroupInformation = new
	 * ArrayList<>(); boolean isGroupType = false; boolean isHeadquarter = false;
	 * DbDataObject dboOrgUnit = null; if (orgUnitId.equals("0")) { dboOrgUnit =
	 * dbr.searchDbObjectBySingleFilter(svCONST.OBJECT_TYPE_ORG_UNITS, VC.NAME,
	 * VC.HEADQUARTER, svr); isHeadquarter = true; } else { dboOrgUnit =
	 * dbr.searchDbObjectBySingleFilter(svCONST.OBJECT_TYPE_ORG_UNITS, VC.NAME,
	 * orgUnitId, svr); } if (dboOrgUnit == null) { throw (new
	 * SvException(VC.dala_error_org_unit_not_found, svr.getInstanceUser())); } for
	 * (int i = 0; i < jsonData.size(); i++) { JsonObject obj =
	 * jsonData.get(i).getAsJsonObject(); DbDataObject dboObjectToHandle = null; if
	 * (obj.get(VC.SVAROG_USERS + "." + VC.OBJECT_ID) != null) { dboObjectToHandle =
	 * svr.getObjectById(obj.get(VC.SVAROG_USERS + "." + VC.OBJECT_ID).getAsLong(),
	 * svCONST.OBJECT_TYPE_USER, null); } if (dboObjectToHandle == null) {
	 * dboObjectToHandle = svr.getObjectById( obj.get(VC.SVAROG_USER_GROUPS + "." +
	 * VC.OBJECT_ID).getAsLong(), svCONST.OBJECT_TYPE_GROUP, null); isGroupType =
	 * true; if (dboObjectToHandle == null) { throw (new
	 * SvException(VC.dala_error_obj_not_found, svr.getInstanceUser())); } }
	 * ReentrantLock lock = null; try { lock =
	 * SvLock.getLock(String.valueOf(dboObjectToHandle.getObjectId()), false, 0); if
	 * (lock == null) { throw (new
	 * SvException(VC.dala_error_object_used_by_other_session,
	 * svr.getInstanceUser())); } try { DbDataObject dbLinkType =
	 * SvLink.getLinkType(VC.POA, svCONST.OBJECT_TYPE_USER,
	 * dboOrgUnit.getObjectType()); if (isGroupType) { userGroupInformation =
	 * dbw.linkSubOrgUnitsWithUserOrUserGroup(dboObjectToHandle,
	 * dboOrgUnit.getVal(VC.NAME).toString(), true, localeId, dbLinkType, dbr, svl,
	 * svr); } else { if (isHeadquarter) { result =
	 * dbw.createLinkBetweenUserAndOrgUnitHierarchically(dboObjectToHandle,
	 * dboOrgUnit, dbLinkType, dbr, localeId, svw, svr); } else {
	 * dbw.linkSubOrgUnitsWithUserOrUserGroup(dboObjectToHandle,
	 * dboOrgUnit.getVal(VC.NAME).toString(), false, localeId, dbLinkType, dbr, svl,
	 * svr); } } } catch (SvException e) { log4j.info(e.getFormattedMessage()); } }
	 * finally { if (lock != null) {
	 * SvLock.releaseLock(String.valueOf(dboObjectToHandle.getObjectId()), lock); }
	 * } } if (isGroupType) { result = I18n.getText(localeId,
	 * VC.dala_success_attached_user_to_org_unit); result =
	 * userGroupInformation.toString(); } else { if (!isHeadquarter) { result =
	 * I18n.getText(localeId, VC.dala_success_attached_user_to_org_unit); } } }
	 * return result; }
	 */

	/*
	 * Archived on 13/09/2024 public String detachUsersorUserGroupsToOrgUnit(String
	 * orgUnitId, JsonArray jsonData, String sessionId) throws Exception { String
	 * result = VC.dala_error_user_to_org_unit_detach; DbReader rdr = null; DbWriter
	 * wr = null; ArrayList<String> usersNotLinkedToOrgUnit = null;
	 * ArrayList<String> userGroupInformation = null; boolean isGroupType = false;
	 * boolean isHeadquarter = false; try (SvReader svr = new SvReader(sessionId);
	 * SvWriter svw = new SvWriter(svr); SvLink svl = new SvLink(svw)) {
	 * svw.setAutoCommit(false); rdr = new DbReader(); wr = new DbWriter();
	 * usersNotLinkedToOrgUnit = new ArrayList<>(); userGroupInformation = new
	 * ArrayList<>(); String localeId = svr.getUserLocaleId(svr.getInstanceUser());
	 * DbDataObject dboOrgUnit = null; if (orgUnitId.equals("0")) { dboOrgUnit =
	 * rdr.searchDbObjectBySingleFilter(svCONST.OBJECT_TYPE_ORG_UNITS, VC.NAME,
	 * VC.HEADQUARTER, svr); isHeadquarter = true; } else { dboOrgUnit =
	 * rdr.searchDbObjectBySingleFilter(svCONST.OBJECT_TYPE_ORG_UNITS, VC.NAME,
	 * orgUnitId, svr); } if (dboOrgUnit == null) { throw (new
	 * SvException(VC.dala_error_org_unit_not_found, svr.getInstanceUser())); }
	 * DbDataArray subOrgUnits = new DbDataArray(); // check if parent exist for
	 * (int i = 0; i < jsonData.size(); i++) { JsonObject obj =
	 * jsonData.get(i).getAsJsonObject(); DbDataObject dboObjectToHandle = null; if
	 * (obj.get(VC.SVAROG_USERS + "." + VC.OBJECT_ID) != null) { dboObjectToHandle =
	 * svr.getObjectById(obj.get(VC.SVAROG_USERS + "." + VC.OBJECT_ID).getAsLong(),
	 * svCONST.OBJECT_TYPE_USER, null); } if (dboObjectToHandle == null) {
	 * dboObjectToHandle = svr.getObjectById( obj.get(VC.SVAROG_USER_GROUPS + "." +
	 * VC.OBJECT_ID).getAsLong(), svCONST.OBJECT_TYPE_GROUP, null); isGroupType =
	 * true; if (dboObjectToHandle == null) { throw (new
	 * SvException(VC.dala_error_obj_not_found, svr.getInstanceUser())); } }
	 * ReentrantLock lock = null; try { lock =
	 * SvLock.getLock(String.valueOf(dboObjectToHandle.getObjectId()), false, 0); if
	 * (lock == null) { throw (new
	 * SvException(VC.dala_error_object_used_by_other_session,
	 * svr.getInstanceUser())); } try { if (isGroupType) { int
	 * countSuccessfullyDetachedUsers = 0; // informations for the user group
	 * userGroupInformation .add(dboObjectToHandle.getVal(VC.GROUP_NAME) != null ?
	 * I18n.getText(localeId, VC.dala_user_group_name) +
	 * dboObjectToHandle.getVal(VC.GROUP_NAME).toString() : VC.NOT_AVAILABLE_NA); //
	 * we fetch only additional users with this link // since default users will be
	 * only from type users // and // administrators DbDataObject
	 * dboLinkBetweenUserAndUserGroup = SvReader.getLinkType(VC.USER_GROUP,
	 * svCONST.OBJECT_TYPE_USER, dboObjectToHandle.getObjectType()); DbDataArray
	 * arrayAttachedUsers =
	 * svr.getObjectsByLinkedId(dboObjectToHandle.getObjectId(),
	 * dboObjectToHandle.getObjectType(), dboLinkBetweenUserAndUserGroup,
	 * svCONST.OBJECT_TYPE_USER, true, null, 0, 0);
	 * userGroupInformation.add(I18n.getText(localeId,
	 * VC.dala_user_group_total_users) + String.valueOf(arrayAttachedUsers.size()));
	 * if (!arrayAttachedUsers.getItems().isEmpty()) { DbDataObject dbLinkType =
	 * SvLink.getLinkType(VC.POA, svCONST.OBJECT_TYPE_USER,
	 * dboOrgUnit.getObjectType()); for (DbDataObject dboUser :
	 * arrayAttachedUsers.getItems()) { subOrgUnits =
	 * rdr.getAppropriateSubOrgUnits(dboUser, dboOrgUnit, svr); if
	 * (!subOrgUnits.getItems().isEmpty()) { for (DbDataObject dboSubOrgUnit :
	 * subOrgUnits.getItems()) { DbDataObject dbLinkObj =
	 * rdr.getLinkObject(dboUser.getObjectId(), dboSubOrgUnit.getObjectId(),
	 * dbLinkType.getObjectId(), svr); if (dbLinkObj != null) {
	 * wr.linkDelete(dboUser, dboSubOrgUnit, VC.POA, svr, svw); if
	 * (dboSubOrgUnit.getObjectId().equals(dboOrgUnit.getObjectId())) {
	 * countSuccessfullyDetachedUsers++; } } } } } }
	 * userGroupInformation.add(I18n.getText(localeId,
	 * VC.dala_user_group_processed_users) +
	 * String.valueOf(countSuccessfullyDetachedUsers)); } else { DbDataObject
	 * dbLinkType = SvLink.getLinkType(VC.POA, dboObjectToHandle.getObjectType(),
	 * dboOrgUnit.getObjectType()); if (isHeadquarter) { result =
	 * wr.removeLinkBetweenUserAndOrgUnitHierarchically(dboObjectToHandle,
	 * dboOrgUnit, dbLinkType, rdr, localeId, svw, svr); } else { subOrgUnits =
	 * rdr.getAppropriateSubOrgUnits(dboObjectToHandle, dboOrgUnit, svr); if
	 * (!subOrgUnits.getItems().isEmpty()) { for (DbDataObject dboSubOrgUnit :
	 * subOrgUnits.getItems()) { DbDataObject dbLinkObj =
	 * rdr.getLinkObject(dboObjectToHandle.getObjectId(),
	 * dboSubOrgUnit.getObjectId(), dbLinkType.getObjectId(), svr); if (dbLinkObj !=
	 * null) { wr.linkDelete(dboObjectToHandle, dboSubOrgUnit, VC.POA, svr, svw); }
	 * else { if (dboSubOrgUnit.getObjectId().equals(dboOrgUnit.getObjectId())) {
	 * usersNotLinkedToOrgUnit
	 * .add(dboObjectToHandle.getVal(VC.USER_NAME).toString()); } } } } else {
	 * usersNotLinkedToOrgUnit.add(dboObjectToHandle.getVal(VC.USER_NAME).toString()
	 * ); } } } } catch (SvException e) { log4j.info(e.getFormattedMessage()); } }
	 * finally { if (lock != null) {
	 * SvLock.releaseLock(String.valueOf(dboObjectToHandle.getObjectId()), lock); }
	 * } } svw.dbCommit(); if (!isHeadquarter) { if (usersNotLinkedToOrgUnit != null
	 * && !usersNotLinkedToOrgUnit.isEmpty()) { result =
	 * I18n.getText(svr.getUserLocaleId(svr.getInstanceUser()),
	 * VC.dala_success_these_users_do_not_belong_to_the_selected_org_unit) + " " +
	 * usersNotLinkedToOrgUnit.toString(); } else { result =
	 * I18n.getText(svr.getUserLocaleId(svr.getInstanceUser()),
	 * VC.dala_success_detach_user_to_org_unit); } } } return result; }
	 */

	/*
	 * Archived on 04/10/2024 To be used after DAL component revork
	 * 
	 * @Path("/getDALCalculationsPerCase/{sessionId}/{disaster_id}")
	 * 
	 * @GET
	 * 
	 * @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	 * 
	 * @Produces("application/json") public Response
	 * getDALCalculationsPerCase(@PathParam("sessionId") String sessionId,
	 * 
	 * @PathParam("disaster_id") long disaster_id, @Context HttpServletRequest
	 * httpRequest) { ResponseHandler jrh = new ResponseHandler(); DbReader dbr =
	 * null; try (SvReader svr = new SvReader(sessionId);) { dbr = new DbReader();
	 * JsonArray jArry = new JsonArray(); DbDataObject disaster =
	 * svr.getObjectById(disaster_id, SvReader.getTypeIdByName(VC.DISASTER), null);
	 * if (disaster != null) { JsonObject resultObj = new JsonObject(); JsonObject
	 * total = new JsonObject(); JsonObject totalOnlyDamage = new JsonObject();
	 * JsonObject totalOnlyLoss = new JsonObject(); int countTotal = 0; int
	 * countOnlyDamage = 0; int countOnlyLoss = 0; BigDecimal totalDamageLoss = new
	 * BigDecimal(0); BigDecimal totalDamage = new BigDecimal(0); BigDecimal
	 * totalLoss = new BigDecimal(0); BigDecimal result = new BigDecimal(0);
	 * DbDataArray dalAssetClaims = dbr.findDALCalculationArray(VC.codeValue_1,
	 * disaster.getObjectId(), null, null, null, null, svr); for (DbDataObject
	 * dalAssetClaim : dalAssetClaims.getItems()) { String lcuTotalDamage =
	 * dalAssetClaim.getVal(VC.LCU_TOTAL_DAMAGE).toString(); String lcuTotalLoss =
	 * dalAssetClaim.getVal(VC.LCU_TOTAL_LOSS).toString(); if
	 * (!lcuTotalDamage.equals("0.00") && !lcuTotalLoss.equals("0.00")) {
	 * totalDamageLoss = totalDamageLoss.add(new BigDecimal(lcuTotalDamage));
	 * totalDamageLoss = totalDamageLoss.add(new BigDecimal(lcuTotalLoss));
	 * ++countTotal; } else if (!lcuTotalDamage.equals("0.00") &&
	 * lcuTotalLoss.equals("0.00")) { totalDamage = totalDamage.add(new
	 * BigDecimal(lcuTotalDamage)); ++countOnlyDamage; } else if
	 * (lcuTotalDamage.equals("0.00") && !lcuTotalLoss.equals("0.00")) { totalLoss =
	 * totalLoss.add(new BigDecimal(lcuTotalLoss)); ++countOnlyLoss; } } if
	 * (countTotal == 0) { total.addProperty("total_cases_damage_and_loss_cnt", 0);
	 * total.addProperty("total_amount", 0);
	 * total.addProperty("total_amont_per_case", 0); } else {
	 * total.addProperty("total_cases_damage_and_loss_cnt", countTotal);
	 * total.addProperty("total_amount", totalDamageLoss); try { result =
	 * totalDamageLoss.divide(new BigDecimal(countTotal)); } catch (Exception e) {
	 * result = totalDamageLoss.divide(new BigDecimal(countTotal), 2,
	 * RoundingMode.HALF_UP); } total.addProperty("total_amount_per_case", result);
	 * }
	 * 
	 * if (countOnlyDamage == 0) {
	 * totalOnlyDamage.addProperty("total_cases_damage_cnt", 0);
	 * totalOnlyDamage.addProperty("total_damage", 0);
	 * totalOnlyDamage.addProperty("total_damage_per_case", 0); } else {
	 * totalOnlyDamage.addProperty("total_cases_damage_cnt", countOnlyDamage);
	 * totalOnlyDamage.addProperty("total_damage", totalDamage); try { result =
	 * totalDamage.divide(new BigDecimal(countOnlyDamage)); } catch (Exception ex) {
	 * result = totalDamage.divide(new BigDecimal(countOnlyDamage), 2,
	 * RoundingMode.HALF_UP); } totalOnlyDamage.addProperty("total_damage_per_case",
	 * result); }
	 * 
	 * if (countOnlyLoss == 0) { totalOnlyLoss.addProperty("total_cases_loss_cnt",
	 * 0); totalOnlyLoss.addProperty("total_loss", 0);
	 * totalOnlyLoss.addProperty("total_loss_per_case", 0); } else {
	 * totalOnlyLoss.addProperty("total_cases_loss_cnt", countOnlyLoss);
	 * totalOnlyLoss.addProperty("total_loss", totalLoss); try { result =
	 * totalLoss.divide(new BigDecimal(countOnlyLoss)); } catch (Exception ex) {
	 * result = totalLoss.divide(new BigDecimal(countOnlyLoss), 2,
	 * RoundingMode.HALF_UP); } totalOnlyLoss.addProperty("total_loss_per_case",
	 * result); } resultObj.add("damage_and_loss", total); resultObj.add("damage",
	 * totalOnlyDamage); resultObj.add("loss", totalOnlyLoss); jArry.add(resultObj);
	 * jrh.create(MessageType.SUCCESS,
	 * I18n.getText(VC.dala_success_get_calculations),
	 * I18n.getText(VC.dala_success_get_calculations), jArry); } else { throw (new
	 * SvException(VC.dala_error_no_disaster_found, svr.getInstanceUser())); } }
	 * catch (Exception e) { return handleException(e, jrh,
	 * VC.dala_error_get_calculations); } return
	 * Response.status(200).entity(jrh.getAll().toString()).build(); }
	 */

	/*
	 * Archived on 17.10/2024
	 * 
	 * @Path("/getTableFieldListByEntityType/{session_id}/{table_name}/{type}")
	 * 
	 * @Deprecated
	 * 
	 * @GET
	 * 
	 * @Produces("application/json") public Response
	 * getTableFieldListByEntityType(@PathParam("session_id") String sessionId,
	 * 
	 * @PathParam("table_name") String table_name, @PathParam("type") String
	 * entity_type,
	 * 
	 * @Context HttpServletRequest httpRequest) { JsonArray jArray = new
	 * JsonArray(); try (SvReader svr = new SvReader(sessionId);) { if
	 * (entity_type.equals(VC.physical)) { jArray =
	 * prepareJsonForPhysicalEntity(table_name, VC.EMPTY_STRING); } else { jArray =
	 * prepareJsonForLegalEntity(table_name, VC.EMPTY_STRING); } } catch
	 * (SvException e) { log4j.error(e.getFormattedMessage(), e); return
	 * Response.status(401).entity(e.getFormattedMessage()).build(); } return
	 * Response.status(200).entity(jArray.toString()).build(); }
	 */

	/*
	 * Archived on 21/10/2024
	 * 
	 * @Path("/isValuationDetailsNeeded/{sessionId}/{object_id}")
	 * 
	 * @GET
	 * 
	 * @Produces("text/html;charset=utf-8") public Response
	 * isValuationDetailsNeeded(@PathParam("sessionId") String sessionId,
	 * 
	 * @PathParam("object_id") Long object_id) { String result = VC.EMPTY_STRING;
	 * result = "true"; /* SvReader svr = null; try { svr = new SvReader(sessionId);
	 * DbDataObject assetType = svr.getObjectById(object_id,
	 * SvReader.getTypeIdByName(VC.ASSET_TYPE), null); if
	 * (!Objects.isNull(assetType)) { String category =
	 * assetType.getVal(VC.CATEGORY).toString(); switch (category) { case
	 * VC.codeValue_11: case VC.codeValue_12: case VC.codeValue_21: case
	 * VC.codeValue_41: case VC.codeValue_51: result = "true"; break; case
	 * VC.codeValue_13: case VC.codeValue_22: case VC.codeValue_32: case
	 * VC.codeValue_42: case VC.codeValue_52: case VC.codeValue_61: case
	 * VC.codeValue_62: case VC.codeValue_63: case VC.codeValue_64: result =
	 * "false"; break; case VC.codeValue_31: String type =
	 * assetType.getVal(VC.TYPE).toString(); switch (type) { case VC.codeValue_311:
	 * case VC.codeValue_312: case VC.codeValue_314: result = "true"; break; case
	 * VC.codeValue_313: result = "false"; default: break; } break; default: break;
	 * } } } catch (Exception e) { log4j.error("General error: ", e); } finally { if
	 * (svr != null) svr.release(); }
	 */
	// return Response.status(200).entity(result).build();
	// }
}
