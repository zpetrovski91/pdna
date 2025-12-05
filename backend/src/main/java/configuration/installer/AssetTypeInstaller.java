package configuration.installer;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.prtech.pdna.DbReader;
import com.prtech.pdna.VC;
import com.prtech.svarog.SvException;
import com.prtech.svarog.SvReader;
import com.prtech.svarog.SvWriter;
import com.prtech.svarog_common.DbDataArray;
import com.prtech.svarog_common.DbDataObject;
import com.prtech.svarog_common.DbQueryExpression;
import com.prtech.svarog_common.DbQueryObject;
import com.prtech.svarog_common.DbQueryObject.DbJoinType;
import com.prtech.svarog_common.DbQueryObject.LinkType;
import com.prtech.svarog_common.DbSearchCriterion;
import com.prtech.svarog_common.DbSearchCriterion.DbCompareOperand;
import com.prtech.svarog_common.DbSearchExpression;

public class AssetTypeInstaller {

	static final Logger log4j = LogManager.getLogger(DbReader.class.getName());

	public DbDataArray getCodeListItemsWithLabelInfo(String codelistName, String locale, SvReader svr)
			throws SvException {
		DbSearchExpression dbse = new DbSearchExpression();
		DbSearchExpression dbse1 = new DbSearchExpression();
		DbQueryExpression dqe = new DbQueryExpression();
		DbDataObject svarogCodes = SvReader.getDbtByName(VC.SVAROG_CODES);
		DbDataObject svarogLabels = SvReader.getDbtByName(VC.SVAROG_LABELS);
		DbSearchCriterion dbc1 = new DbSearchCriterion(VC.PARENT_CODE_VALUE, DbCompareOperand.EQUAL, codelistName);
		DbSearchCriterion dbc2 = new DbSearchCriterion(VC.LOCALE_ID, DbCompareOperand.EQUAL, locale);
		dbse.addDbSearchItem(dbc1);
		dbse1.addDbSearchItem(dbc2);
		DbQueryObject dqoDal = new DbQueryObject(svarogCodes, dbse, DbJoinType.INNER, null, LinkType.CUSTOM_FREETEXT,
				null, null);
		dqoDal.setCustomFreeTextJoin(" on tbl0.label_code = tbl1.label_code ");
		DbQueryObject dqoDal2 = new DbQueryObject(svarogLabels, dbse1, null, null);
		dqe.addItem(dqoDal);
		dqe.addItem(dqoDal2);
		DbDataArray result = svr.getObjects(dqe, null, null);
		log4j.info("Total subsectors fetched: " + result.getItems().size());
		return result;

	}

	public DbDataObject createDbDataObjectAssetType(String subsectorCode, String categoryCode, String assetTypeType,
			String additional, SvReader svr) throws SvException {
		DbDataObject dbo = new DbDataObject();
		dbo.setObjectType(SvReader.getTypeIdByName(VC.ASSET_TYPE));
		if (subsectorCode != null) {

			dbo.setVal(VC.SUBSECTOR, subsectorCode);
		}
		dbo.setVal(VC.CATEGORY, categoryCode);
		if (assetTypeType != null) {
			dbo.setVal(VC.TYPE, assetTypeType);
		}

		if (additional != null) {
			dbo.setVal(VC.ADDITIONAL, additional);
		}
		dbo.setVal(VC.NAME, VC.DEFAULT);
		dbo.setVal(VC.CURRENCY, VC.DEFAULT_CURRENCY);
		dbo.setVal(VC.UNIT, VC.DEFAULT_UNIT);
		String assetName = generateAssetTypeName(dbo, svr);
		dbo.setVal(VC.ASSET_NAME, assetName);
		dbo.setVal(VC.REPLACEMENT_COST_UNIT, VC.DEFAULT_VALUATION);
		dbo.setVal(VC.STANDARD_RECOVERY, VC.DEFAULT_VALUATION);
		dbo.setVal(VC.CATCH_PER_DAY, VC.DEFAULT_VALUATION);
		dbo.setVal(VC.EXPECTED_YIELD, VC.DEFAULT_VALUATION);
		dbo.setVal(VC.ESTIMATED_PRICE, VC.DEFAULT_VALUATION);
		dbo.setVal(VC.STD_INCOME_PER_UNIT, VC.DEFAULT_VALUATION);
		return dbo;
	}

	public void installDefaultAssetTypesAccordingCodesConfiguration(String locale, SvReader svr, SvWriter svw,
			Boolean shouldCommit) throws SvException {
		DbDataArray generatedObjects = new DbDataArray();
		DbDataArray generatedObjectsWithoutAdditionals = new DbDataArray();
		DbDataArray generatedObjectsWithoutTypes = new DbDataArray();
		DbReader dbreader = new DbReader();
		DbDataArray subsectors;
		String subsectorCode;
		String categoryCode;
		List<DbDataObject> categories = new ArrayList<DbDataObject>();
		DbDataArray types;
		String typeCode;
		DbDataArray additionals;
		String additionalCode;
		int commitCount = 0;
		subsectors = getCodeListItemsWithLabelInfo(VC.SUBSECTOR_CODELIST, locale, svr);
		for (DbDataObject dbo : subsectors.getItems()) {
			subsectorCode = dbo.getVal("TBL0_CODE_VALUE").toString();
			if (subsectorCode != null) {
				categories = dbreader.getDependentAssetType(subsectorCode, svr).getSortedItems(VC.CODE_VALUE);
				if (categories != null && !categories.isEmpty()) {
					for (DbDataObject category : categories) {
						categoryCode = category.getVal(VC.CODE_VALUE).toString();
						types = dbreader.getDependentAssetType(categoryCode, svr);
						if (types != null && !types.getItems().isEmpty()) {
							for (DbDataObject type : types.getItems()) {
								typeCode = type.getVal(VC.CODE_VALUE).toString();
								additionals = dbreader.getDependentAssetType(typeCode, svr);
								if (additionals != null && !additionals.getItems().isEmpty()) {
									for (DbDataObject additional : additionals.getItems()) {
										additionalCode = additional.getVal(VC.CODE_VALUE).toString();
										DbDataArray arr = checkIfAdditionalExistsInDb(subsectorCode, categoryCode,
												typeCode, additionalCode, svr);
										if (arr.isEmpty()) {
											DbDataObject finalObject = createDbDataObjectAssetType(subsectorCode,
													categoryCode, typeCode, additionalCode, svr);
											generatedObjects.addDataItem(finalObject);
											commitCount++;
											if (commitCount == 10) {
												svw.saveObject(generatedObjects, shouldCommit);
												commitCount = 0;
												generatedObjects = new DbDataArray();
											}
										} else {
											log4j.info("Object already exists: " + additionalCode);
										}
									}
								} else {
									DbDataArray existingObjects = checkIfTypeExistsInDb(subsectorCode, categoryCode,
											typeCode, svr);
									if (existingObjects.isEmpty()) {
										DbDataObject finalObject1 = createDbDataObjectAssetType(subsectorCode,
												categoryCode, typeCode, null, svr);
										generatedObjectsWithoutAdditionals.addDataItem(finalObject1);
										commitCount++;

										if (commitCount == 10) {
											svw.saveObject(generatedObjectsWithoutAdditionals, shouldCommit);
											commitCount = 0;
											generatedObjectsWithoutAdditionals = new DbDataArray();
										}
									}

								}
							}
						} else {
							DbDataArray existingObjects = checkIfCategoryExistsInDb(subsectorCode, categoryCode, svr);
							if (existingObjects.isEmpty()) {
								DbDataObject finalObject2 = createDbDataObjectAssetType(subsectorCode, categoryCode,
										null, null, svr);
								generatedObjectsWithoutTypes.addDataItem(finalObject2);
								commitCount++;

								if (commitCount == 10) {
									svw.saveObject(generatedObjectsWithoutTypes, shouldCommit);
									commitCount = 0;
									generatedObjectsWithoutTypes = new DbDataArray();
								}
							}
						}
					}
				} else {
					log4j.info("No categories found for subsector " + subsectorCode);
				}
				if (!generatedObjects.isEmpty()) {
					svw.saveObject(generatedObjects, shouldCommit);
				}
				if (!generatedObjectsWithoutAdditionals.isEmpty()) {
					svw.saveObject(generatedObjectsWithoutAdditionals, shouldCommit);
				}
				if (!generatedObjectsWithoutTypes.isEmpty()) {
					svw.saveObject(generatedObjectsWithoutTypes, shouldCommit);
				}
			}
		}
	}

	public DbDataArray checkIfAdditionalExistsInDb(String subsectorCode, String categoryCode, String typeCode,
			String additionalCode, SvReader svr) throws SvException {
		DbDataArray array = null;
		DbSearchExpression dbse = new DbSearchExpression();
		DbSearchCriterion dbc1 = new DbSearchCriterion(VC.SUBSECTOR, DbCompareOperand.EQUAL, subsectorCode);
		DbSearchCriterion dbc2 = new DbSearchCriterion(VC.CATEGORY, DbCompareOperand.EQUAL, categoryCode);
		DbSearchCriterion dbc3 = new DbSearchCriterion(VC.TYPE, DbCompareOperand.EQUAL, typeCode);
		DbSearchCriterion dbc4 = new DbSearchCriterion(VC.ADDITIONAL, DbCompareOperand.EQUAL, additionalCode);
		DbSearchCriterion dbc5 = new DbSearchCriterion(VC.NAME, DbCompareOperand.EQUAL, VC.DEFAULT);
		DbSearchCriterion dbc6 = new DbSearchCriterion(VC.CURRENCY, DbCompareOperand.EQUAL, VC.DEFAULT_CURRENCY);
		DbSearchCriterion dbc7 = new DbSearchCriterion(VC.UNIT, DbCompareOperand.EQUAL, VC.DEFAULT_UNIT);
		dbse.addDbSearchItem(dbc1).addDbSearchItem(dbc2).addDbSearchItem(dbc3).addDbSearchItem(dbc4)
				.addDbSearchItem(dbc5).addDbSearchItem(dbc6).addDbSearchItem(dbc7);
		array = svr.getObjects(dbse, SvReader.getTypeIdByName(VC.ASSET_TYPE), null, null, null);
		return array;
	}

	public DbDataArray checkIfTypeExistsInDb(String subsectorCode, String categoryCode, String typeCode, SvReader svr)
			throws SvException {
		DbDataArray array = null;
		DbSearchExpression dbse = new DbSearchExpression();
		DbSearchCriterion dbc1 = new DbSearchCriterion(VC.SUBSECTOR, DbCompareOperand.EQUAL, subsectorCode);
		DbSearchCriterion dbc2 = new DbSearchCriterion(VC.CATEGORY, DbCompareOperand.EQUAL, categoryCode);
		DbSearchCriterion dbc3 = new DbSearchCriterion(VC.TYPE, DbCompareOperand.EQUAL, typeCode);
		DbSearchCriterion dbc4 = new DbSearchCriterion(VC.NAME, DbCompareOperand.EQUAL, VC.DEFAULT);
		DbSearchCriterion dbc5 = new DbSearchCriterion(VC.CURRENCY, DbCompareOperand.EQUAL, VC.DEFAULT_CURRENCY);
		DbSearchCriterion dbc6 = new DbSearchCriterion(VC.UNIT, DbCompareOperand.EQUAL, VC.DEFAULT_UNIT);
		dbse.addDbSearchItem(dbc1).addDbSearchItem(dbc2).addDbSearchItem(dbc3).addDbSearchItem(dbc4)
				.addDbSearchItem(dbc5).addDbSearchItem(dbc6);
		array = svr.getObjects(dbse, SvReader.getTypeIdByName(VC.ASSET_TYPE), null, null, null);
		return array;
	}

	public DbDataArray checkIfCategoryExistsInDb(String subsectorCode, String categoryCode, SvReader svr)
			throws SvException {
		DbDataArray array = null;
		DbSearchExpression dbse = new DbSearchExpression();
		DbSearchCriterion dbc1 = new DbSearchCriterion(VC.SUBSECTOR, DbCompareOperand.EQUAL, subsectorCode);
		DbSearchCriterion dbc2 = new DbSearchCriterion(VC.CATEGORY, DbCompareOperand.EQUAL, categoryCode);
		DbSearchCriterion dbc3 = new DbSearchCriterion(VC.NAME, DbCompareOperand.EQUAL, VC.DEFAULT);
		DbSearchCriterion dbc4 = new DbSearchCriterion(VC.CURRENCY, DbCompareOperand.EQUAL, VC.DEFAULT_CURRENCY);
		DbSearchCriterion dbc5 = new DbSearchCriterion(VC.UNIT, DbCompareOperand.EQUAL, VC.DEFAULT_UNIT);
		dbse.addDbSearchItem(dbc1).addDbSearchItem(dbc2).addDbSearchItem(dbc3).addDbSearchItem(dbc4)
				.addDbSearchItem(dbc5);
		array = svr.getObjects(dbse, SvReader.getTypeIdByName(VC.ASSET_TYPE), null, null, null);
		return array;

	}

	public String generateAssetTypeName(DbDataObject dbo, SvReader svr) throws SvException {
		String name = dbo.getAsString(VC.NAME);
		String type = VC.EMPTY_STRING;
		String category = VC.EMPTY_STRING;
		DbReader dbr = new DbReader();
		if (dbo.getAsString(VC.SUBSECTOR).equals(VC.codeValue_6)) {
			type = "item";
		} else {
			type = dbr.findLabelNameByCode(dbo.getAsString(VC.TYPE), VC.ASSET_TYPE_TYPE, svr);
		}
		category = dbr.findLabelNameByCode(dbo.getAsString(VC.CATEGORY), VC.SUBSECTOR_CATEGORY, svr);
		return category + "; " + type + ", " + name;
	}

}
