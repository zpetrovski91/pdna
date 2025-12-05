package objects.calculation;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.prtech.pdna.DbReader;
import com.prtech.pdna.DbWriter;
import com.prtech.pdna.VC;
import com.prtech.svarog.SvException;
import com.prtech.svarog.SvReader;
import com.prtech.svarog.SvWriter;
import com.prtech.svarog_common.DbDataArray;
import com.prtech.svarog_common.DbDataObject;

/**
 * Class that used the old DAL architecture, replaced with DL_CUMULATIVE
 * architecture
 * 
 */
@Deprecated
public class DAL {

	static final Logger log4j = LogManager.getLogger(DAL.class.getName());
	public String dal_by;
	public String subsector;
	public String region;
	public float disaster_id;
	public float disaster_claim_id;
	public float asset_claim_id;
	public float stored_inp_dstr;
	public float lcu_stored_inp_dstr;
	public float lcu_products_dstr;
	public float lcu_assets_damage;
	public float lcu_total_damage;
	public float lcu_production_loss;
	public float maintenance_pdc;
	public float lcu_total_loss;

	public DAL() {
	}

	static DbDataObject setValues(DbDataObject obj, DAL dal) {
		obj.setVal(VC.DAL_BY, dal.dal_by);
		obj.setVal(VC.SUBSECTOR, dal.subsector);
		obj.setVal(VC.REGION, dal.region);
		obj.setVal(VC.DISASTER_ID, dal.disaster_id);
		obj.setVal(VC.DISASTER_CLAIM_ID, dal.disaster_claim_id);
		obj.setVal(VC.ASSET_CLAIM_ID, dal.asset_claim_id);
		obj.setVal(VC.STORED_INP_DSTR, dal.stored_inp_dstr);
		obj.setVal(VC.LCU_STORED_INP_DSTR, dal.lcu_stored_inp_dstr);
		obj.setVal(VC.LCU_PRODUCTS_DSTR, dal.lcu_products_dstr);
		obj.setVal(VC.LCU_ASSETS_DAMAGE, dal.lcu_assets_damage);
		obj.setVal(VC.LCU_TOTAL_DAMAGE, dal.lcu_total_damage);
		obj.setVal(VC.LCU_PRODUCTION_LOSS, dal.lcu_production_loss);
		obj.setVal(VC.MAINTENANCE_PDC, dal.maintenance_pdc);
		obj.setVal(VC.LCU_TOTAL_LOSS, dal.lcu_total_loss);
		return obj;
	}

	public static DbDataObject setValues(DbDataObject newObj, DbDataObject oldObj) {
		oldObj.setVal(VC.STORED_INP_DSTR, newObj.getVal(VC.STORED_INP_DSTR));
		oldObj.setVal(VC.LCU_STORED_INP_DSTR, newObj.getVal(VC.LCU_STORED_INP_DSTR));
		oldObj.setVal(VC.LCU_PRODUCTS_DSTR, newObj.getVal(VC.LCU_PRODUCTS_DSTR));
		oldObj.setVal(VC.LCU_ASSETS_DAMAGE, newObj.getVal(VC.LCU_ASSETS_DAMAGE));
		oldObj.setVal(VC.LCU_TOTAL_DAMAGE, newObj.getVal(VC.LCU_TOTAL_DAMAGE));
		oldObj.setVal(VC.LCU_PRODUCTION_LOSS, newObj.getVal(VC.LCU_PRODUCTION_LOSS));
		oldObj.setVal(VC.MAINTENANCE_PDC, newObj.getVal(VC.MAINTENANCE_PDC));
		oldObj.setVal(VC.LCU_TOTAL_LOSS, newObj.getVal(VC.LCU_TOTAL_LOSS));
		return oldObj;
	}

	static void setAllValuesToZero(DbDataObject obj) {
		obj.setVal(VC.STORED_INP_DSTR, new BigDecimal(0L));
		obj.setVal(VC.LCU_STORED_INP_DSTR, new BigDecimal(0L));
		obj.setVal(VC.LCU_PRODUCTS_DSTR, new BigDecimal(0L));
		obj.setVal(VC.LCU_ASSETS_DAMAGE, new BigDecimal(0L));
		obj.setVal(VC.LCU_TOTAL_DAMAGE, new BigDecimal(0L));
		obj.setVal(VC.LCU_PRODUCTION_LOSS, new BigDecimal(0L));
		obj.setVal(VC.MAINTENANCE_PDC, new BigDecimal(0L));
		obj.setVal(VC.LCU_TOTAL_LOSS, new BigDecimal(0L));
	}

	static DAL setValue(DAL dal, String field, Object value) {
		switch (field) {
		case VC.DAL_BY:
			dal.dal_by = value.toString();
			break;
		case VC.SUBSECTOR:
			dal.subsector = value.toString();
			break;
		case VC.REGION:
			dal.region = value.toString();
			break;
		case VC.DISASTER_ID:
			dal.disaster_id = Float.parseFloat(value.toString());
			break;
		case VC.DISASTER_CLAIM_ID:
			dal.disaster_claim_id = Float.parseFloat(value.toString());
			break;
		case VC.ASSET_CLAIM_ID:
			dal.asset_claim_id = Float.parseFloat(value.toString());
			break;
		case VC.STORED_INP_DSTR:
			dal.stored_inp_dstr = Float.parseFloat(value.toString());
			break;
		case VC.LCU_STORED_INP_DSTR:
			dal.lcu_stored_inp_dstr = Float.parseFloat(value.toString());
			break;
		case VC.LCU_PRODUCTS_DSTR:
			dal.lcu_products_dstr = Float.parseFloat(value.toString());
			break;
		case VC.LCU_ASSETS_DAMAGE:
			dal.lcu_assets_damage = Float.parseFloat(value.toString());
			break;
		case VC.LCU_TOTAL_DAMAGE:
			dal.lcu_total_damage = Float.parseFloat(value.toString());
			break;
		case VC.LCU_PRODUCTION_LOSS:
			dal.lcu_production_loss = Float.parseFloat(value.toString());
			break;
		case VC.MAINTENANCE_PDC:
			dal.lcu_assets_damage = Float.parseFloat(value.toString());
			break;
		case VC.LCU_TOTAL_LOSS:
			dal.lcu_total_loss = Float.parseFloat(value.toString());
			break;
		default:
			break;
		}
		return dal;
	}

	static Object getValue(DAL dal, String field) {
		Object o = null;
		switch (field) {
		case VC.DAL_BY:
			o = dal.dal_by;
			break;
		case VC.SUBSECTOR:
			o = dal.subsector;
			break;
		case VC.REGION:
			o = dal.region;
			break;
		case VC.DISASTER_ID:
			o = dal.disaster_id;
			break;
		case VC.DISASTER_CLAIM_ID:
			o = dal.disaster_claim_id;
			break;
		case VC.ASSET_CLAIM_ID:
			o = dal.asset_claim_id;
			break;
		case VC.STORED_INP_DSTR:
			o = dal.stored_inp_dstr;
			break;
		case VC.LCU_STORED_INP_DSTR:
			o = dal.lcu_stored_inp_dstr;
			break;
		case VC.LCU_PRODUCTS_DSTR:
			o = dal.lcu_products_dstr;
			break;
		case VC.LCU_ASSETS_DAMAGE:
			o = dal.lcu_assets_damage;
			break;
		case VC.LCU_TOTAL_DAMAGE:
			o = dal.lcu_total_damage;
			break;
		case VC.LCU_PRODUCTION_LOSS:
			o = dal.lcu_production_loss;
			break;
		case VC.MAINTENANCE_PDC:
			o = dal.maintenance_pdc;
			break;
		case VC.LCU_TOTAL_LOSS:
			o = dal.lcu_total_loss;
			break;
		default:
			break;
		}
		return o;
	}

	public static DbDataObject setBasicValues(String number, DbDataObject assetClaim, DbDataObject disasterClaim,
			DbDataObject disaster, SvReader svr) throws SvException {
		DbDataObject dbo = new DbDataObject();
		dbo.setObjectType(SvReader.getTypeIdByName(VC.DAL));
		dbo.setVal(VC.DAL_BY, number);

		if (assetClaim != null) {
			dbo.setVal(VC.ASSET_CLAIM_ID, assetClaim.getObjectId());
		}
		if (disasterClaim != null) {
			dbo.setVal(VC.DISASTER_CLAIM_ID, disasterClaim.getObjectId());
			DbDataObject location = svr.getObjectById((Long) disasterClaim.getVal(VC.LOCATION_OBJ_ID),
					SvReader.getTypeIdByName(VC.LOCATION), null);
			dbo.setVal(VC.REGION, location.getVal(VC.LEVEL_2));
		}
		if (disaster != null) {
			dbo.setVal(VC.DISASTER_ID, disaster.getObjectId());
		}

		DbDataObject assetType = svr.getObjectById(Long.valueOf(assetClaim.getVal(VC.ASSET_TYPE_ID).toString()),
				SvReader.getTypeIdByName(VC.ASSET_TYPE), null);
		if (!Objects.isNull(assetType)) {
			dbo.setVal(VC.SUBSECTOR, assetType.getVal(VC.SUBSECTOR));
		}

		return dbo;
	}

	private DbDataObject setBasicValuesLevelDisaster(Long l, Long claim_id, String dal_by, String subsectorCodelistVal,
			String region) throws SvException {
		DbDataObject dal = new DbDataObject();
		dal.setObjectType(SvReader.getTypeIdByName(VC.DAL));
		dal.setVal(VC.DAL_BY, dal_by);
		dal.setVal(VC.DISASTER_ID, l);
		dal.setVal(VC.DISASTER_CLAIM_ID, claim_id);
		dal.setVal(VC.SUBSECTOR, subsectorCodelistVal);
		dal.setVal(VC.REGION, region);
		return dal;
	}

	private DbDataObject setBasicValuesLevelDisasterClaimRegion(Long l, String dal_by, String subsectorCodelistVal,
			String region) throws SvException {
		DbDataObject dal = new DbDataObject();
		dal.setObjectType(SvReader.getTypeIdByName(VC.DAL));
		dal.setVal(VC.DAL_BY, dal_by);
		dal.setVal(VC.DISASTER_ID, l);
		dal.setVal(VC.SUBSECTOR, subsectorCodelistVal);
		dal.setVal(VC.REGION, region);
		return dal;
	}

	/**
	 * Make sure that AIC exists
	 * 
	 * @throws Exception
	 * 
	 */
	public void calculateOnLevelAsset(DbDataObject dal, boolean isNewDALObject, DbReader dbr, SvReader svr,
			SvWriter svw) throws Exception {
		DbDataObject assetType = null;
		DbDataObject cld_basic = null;
		DbDataObject additional_cld = null;
		DbDataObject assetClaim = svr.getObjectById(Long.valueOf(dal.getVal(VC.ASSET_CLAIM_ID).toString()),
				SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);
		if (!Objects.isNull(assetClaim)) {
			assetType = svr.getObjectById(Long.valueOf(assetClaim.getVal(VC.ASSET_TYPE_ID).toString()),
					SvReader.getTypeIdByName(VC.ASSET_TYPE), null);
			if (!Objects.isNull(assetType)) {
				cld_basic = svr.getObjectById((Long) assetClaim.getVal(VC.CLD_OBJECT_ID),
						SvReader.getTypeIdByName(VC.CLD_BASIC), null);
				if (!Objects.isNull(cld_basic)) {
					String additionalTableName = dbr.findAdditionalTableName(assetType.getVal(VC.CATEGORY).toString(),
							svr);
					if (!additionalTableName.equals(VC.EMPTY_STRING)) {
						DbDataArray additional_clds = svr.getObjectsByParentId(cld_basic.getObjectId(),
								SvReader.getTypeIdByName(additionalTableName), null);
						if (!additional_clds.isEmpty()) {
							additional_cld = additional_clds.get(0);
						}
					}
				}
				String subsector = assetType.getVal(VC.SUBSECTOR).toString();

				DbDataArray calculations = new DbDataArray();
				// DbDataObject newDAL = new DbDataObject();
				switch (subsector) {
				case VC.codeValue_1:
					// crops
					calculations = calculateOnLevelAssetCrops(assetType, assetClaim, cld_basic, additional_cld, svr);
					break;
				case VC.codeValue_2:
					// livestock
					calculations = calculateOnLevelAssetLivestock(assetType, assetClaim, cld_basic, additional_cld,
							svr);
					break;
				case VC.codeValue_3:
					// aquaculture
					calculations = calculateOnLevelAssetAquaculture(assetType, assetClaim, cld_basic, additional_cld,
							svr);
					break;
				case VC.codeValue_4:
					// fishery
					calculations = calculateOnLevelAssetFishery(assetType, assetClaim, cld_basic, additional_cld, svr);
					break;
				case VC.codeValue_5:
					// forestry
					calculations = calculateOnLevelAssetForestry(assetType, assetClaim, cld_basic, additional_cld, svr);
					break;
				}
				if (calculations.size() == 2) {
					boolean chekIfCalculationsAreEqual = true;
					if (!isNewDALObject) {
						chekIfCalculationsAreEqual = dbr.chekIfCalculationsAreEqual(dal, calculations, svr);
					}

					if (isNewDALObject || chekIfCalculationsAreEqual) {
						DbDataObject newDAL = calculations.get(0);
						DbDataObject newDALSubsector = calculations.get(1);

						// VO DAL GI ZAPISHUVAME VREDNOSTITE KOI SE VO NEWDAL
						dal.setVal(VC.STORED_INP_DSTR, newDAL.getVal(VC.STORED_INP_DSTR));
						dal.setVal(VC.LCU_STORED_INP_DSTR, newDAL.getVal(VC.LCU_STORED_INP_DSTR));
						dal.setVal(VC.LCU_PRODUCTS_DSTR, newDAL.getVal(VC.LCU_PRODUCTS_DSTR));
						dal.setVal(VC.LCU_ASSETS_DAMAGE, newDAL.getVal(VC.LCU_ASSETS_DAMAGE));
						dal.setVal(VC.LCU_TOTAL_DAMAGE, newDAL.getVal(VC.LCU_TOTAL_DAMAGE));
						dal.setVal(VC.LCU_PRODUCTION_LOSS, newDAL.getVal(VC.LCU_PRODUCTION_LOSS));
						dal.setVal(VC.MAINTENANCE_PDC, newDAL.getVal(VC.MAINTENANCE_PDC));
						dal.setVal(VC.LCU_TOTAL_LOSS, newDAL.getVal(VC.LCU_TOTAL_LOSS));
						svw.saveObject(dal);

						// PROVERUVAME DALI POSTOI DALSUBSECTOR
						DbDataObject subsectorDAL = dbr.findDALSubsectorObjectByParentId(dal, svr);

						if (Objects.isNull(subsectorDAL)) {
							DbDataObject findDal1FromDatabase = dbr.findDALCalculationObject(VC.codeValue_1,
									(Long) dal.getVal(VC.DISASTER_ID), (Long) dal.getVal(VC.ASSET_CLAIM_ID), null,
									dal.getVal(VC.SUBSECTOR).toString(), dal.getVal(VC.REGION).toString(), svr);
							newDALSubsector.setParentId(findDal1FromDatabase.getObjectId());
							svw.saveObject(newDALSubsector);
						} else {
							switch (subsector) {
							case VC.codeValue_1:
								new DALCrops().setValues(subsectorDAL, newDALSubsector);
								break;
							case VC.codeValue_2:
								new DALLivestock().setValues(subsectorDAL, newDALSubsector);
								break;
							case VC.codeValue_3:
								new DALAquaculture().setValues(subsectorDAL, newDALSubsector);
								break;
							case VC.codeValue_4:
								new DALFisheries().setValues(subsectorDAL, newDALSubsector);
								break;
							case VC.codeValue_5:
								new DALForestry().setValues(subsectorDAL, newDALSubsector);
								break;
							default:
								break;
							}
							svw.saveObject(subsectorDAL);
						}
					}
				}

			}
		}
	}

	private DbDataArray calculateOnLevelAssetCrops(DbDataObject assetType, DbDataObject assetClaim,
			DbDataObject cld_basic, DbDataObject additional_cld, SvReader svr) throws Exception {
		SvCalculatorExpression svce = new SvCalculatorExpression();
		DbDataArray calculations = new DbDataArray();
		DbDataObject newDAL = new DbDataObject();
		DbDataObject dalCrops = new DbDataObject();
		dalCrops.setObjectType(SvReader.getTypeIdByName(VC.DAL_CROPS));
		newDAL.setObjectType(SvReader.getTypeIdByName(VC.DAL));
		new DALCrops().setAllValuesToZero(dalCrops);
		setAllValuesToZero(newDAL);

		if (assetType.getVal(VC.CATEGORY).equals(VC.codeValue_11)
				|| assetType.getVal(VC.CATEGORY).equals(VC.codeValue_12)) {
			if (!Objects.isNull(cld_basic)) {
				dalCrops.setVal(VC.AREA_FULLY_DSTR, assetClaim.getVal(VC.C_DESTROYED_UNITS));
				dalCrops.setVal(VC.AREA_PARTIALLY_DSTR, assetClaim.getVal(VC.C_DAMAGED_UNITS));
				Object convertPercent = svce.divideTwoValues(cld_basic.getVal(VC.YIELD_REDUCTION),
						new BigDecimal("100"));
				dalCrops.setVal(VC.YIELD_LOSS,
						svce.multiplyTwoValues(assetType.getVal(VC.EXPECTED_YIELD), convertPercent));
				Object obj1 = svce.multiplyTwoValues(dalCrops.getVal(VC.AREA_FULLY_DSTR),
						assetType.getVal(VC.EXPECTED_YIELD));
				Object obj2 = svce.multiplyTwoValues(dalCrops.getVal(VC.AREA_PARTIALLY_DSTR),
						dalCrops.getVal(VC.YIELD_LOSS));
				dalCrops.setVal(VC.TONE_LOSS_PRODUCTION, svce.sumTwoValues(obj1, obj2));
				newDAL.setVal(VC.LCU_PRODUCTION_LOSS,
						svce.multiplyTwoValuesAndDivideOneValue(dalCrops.getVal(VC.TONE_LOSS_PRODUCTION),
								assetType.getVal(VC.STD_INCOME_PER_UNIT), assetType.getVal(VC.EXPECTED_YIELD)));
				/*
				 * if (!Objects.isNull(additional_cld)) { dalCrops.setVal(VC.REPLANTING_COST,
				 * svce.multiplyTwoValues(assetClaim.getVal(VC.C_DESTROYED_UNITS),
				 * additional_cld.getVal(VC.REPLANTING_COST))); }
				 */
				newDAL.setVal(VC.MAINTENANCE_PDC, svce.multiplyTwoValues(assetClaim.getVal(VC.C_DAMAGED_UNITS),
						cld_basic.getVal(VC.RECOVERY_COST)));

				if (assetType.getVal(VC.CATEGORY).equals(VC.codeValue_12)) {
					dalCrops.setVal(VC.REPLACEMENT_VALUE,
							svce.multiplyTwoValuesAndSubstractOneValue(assetClaim.getVal(VC.C_DESTROYED_UNITS),
									assetType.getVal(VC.REPLACEMENT_COST_UNIT), cld_basic.getVal(VC.RETURN_REVENUE)));
				}
			}

		} else {
			if (assetType.getVal(VC.CATEGORY).equals(VC.codeValue_131)) {
				// inputs
				newDAL.setVal(VC.STORED_INP_DSTR, assetClaim.getVal(VC.C_DESTROYED_UNITS));
				newDAL.setVal(VC.LCU_STORED_INP_DSTR, svce.multiplyTwoValues(newDAL.getVal(VC.STORED_INP_DSTR),
						assetType.getVal(VC.REPLACEMENT_COST_UNIT)));
			}
			if (assetType.getVal(VC.TYPE).equals(VC.codeValue_132)) {
				// products
				dalCrops.setVal(VC.SOD_CROPS, assetClaim.getVal(VC.C_DESTROYED_UNITS));
				dalCrops.setVal(VC.LCU_SOD_CROPS, svce.multiplyTwoValues(dalCrops.getVal(VC.SOD_CROPS),
						assetType.getVal(VC.REPLACEMENT_COST_UNIT)));
			}
		}
		Object obj1 = svce.sumTwoValues(dalCrops.getVal(VC.LCU_SOD_CROPS), dalCrops.getVal(VC.REPLACEMENT_VALUE));
		Object obj2 = svce.sumTwoValues(newDAL.getVal(VC.LCU_STORED_INP_DSTR), newDAL.getVal(VC.LCU_ASSETS_DAMAGE));

		newDAL.setVal(VC.LCU_TOTAL_DAMAGE, svce.sumTwoValues(obj1, obj2));
		newDAL.setVal(VC.LCU_TOTAL_LOSS, svce.sumThreeValues(dalCrops.getVal(VC.REPLACEMENT_COST),
				newDAL.getVal(VC.MAINTENANCE_PDC), newDAL.getVal(VC.LCU_PRODUCTION_LOSS)));

		calculations.addDataItem(newDAL);
		calculations.addDataItem(dalCrops);

		return calculations;
	}

	private DbDataArray calculateOnLevelAssetLivestock(DbDataObject assetType, DbDataObject assetClaim,
			DbDataObject cld_basic, DbDataObject additional_cld, SvReader svr) throws Exception {
		SvCalculatorExpression svce = new SvCalculatorExpression();
		DbDataArray calculations = new DbDataArray();
		DbDataObject newDAL = new DbDataObject();
		DbDataObject dalLivestock = new DbDataObject();
		dalLivestock.setObjectType(SvReader.getTypeIdByName(VC.DAL_LIVESTOCK));
		newDAL.setObjectType(SvReader.getTypeIdByName(VC.DAL));
		new DALLivestock().setAllValuesToZero(dalLivestock);
		setAllValuesToZero(newDAL);

		if (assetType.getVal(VC.CATEGORY).equals(VC.codeValue_21)) {
			if (!Objects.isNull(cld_basic)) {
				dalLivestock.setVal(VC.ANIMALS_KILLED, assetClaim.getVal(VC.C_DESTROYED_UNITS));
				dalLivestock.setVal(VC.ANIMALS_INJURED, assetClaim.getVal(VC.C_DAMAGED_UNITS));
				Object total_dead = null;
				if (!Objects.isNull(additional_cld)) {
					BigDecimal avgWeightDead = new BigDecimal("0.00");
					if (additional_cld.getVal(VC.AVG_WEIGHT_DEAD).toString().equals("0.00")) {
						avgWeightDead = new BigDecimal("1.00");
					} else {
						avgWeightDead = new BigDecimal(additional_cld.getVal(VC.AVG_WEIGHT_DEAD).toString());
					}
					total_dead = svce.multiplyThreeValues(assetClaim.getVal(VC.C_DAMAGED_UNITS),
							assetType.getVal(VC.REPLACEMENT_COST_UNIT), avgWeightDead);

					BigDecimal percent = new BigDecimal("0.00");
					BigDecimal total_dead_dec = new BigDecimal(total_dead.toString());

					if (BigDecimal.ZERO.compareTo(total_dead_dec) != 0) {
						try {
							Object product = svce.multiplyTwoValuesAndDivideOneValue(
									cld_basic.getVal(VC.RETURN_REVENUE), new BigDecimal(100), total_dead);
							percent = new BigDecimal(product.toString());
						} catch (Exception e) {
							MathContext mc = new MathContext(2, RoundingMode.HALF_UP);
							BigDecimal product = (BigDecimal) svce
									.multiplyTwoValues(cld_basic.getVal(VC.RETURN_REVENUE), new BigDecimal(100));
							percent = product.divide((BigDecimal) total_dead, mc);
						}
					}

					Object gi = svce.substractTwoValues(assetType.getVal(VC.REPLACEMENT_COST_UNIT), percent);
					dalLivestock.setVal(VC.LCU_ANIMALS_KILLED,
							svce.multiplyThreeValues(assetClaim.getVal(VC.C_DESTROYED_UNITS), avgWeightDead, gi));
				}
				dalLivestock.setVal(VC.OTHER_PRODUCTS_LOST, svce.multiplyTwoValues(
						assetType.getVal(VC.STD_INCOME_PER_UNIT), dalLivestock.getVal(VC.ANIMALS_INJURED)));
				newDAL.setVal(VC.LCU_PRODUCTION_LOSS, dalLivestock.getVal(VC.OTHER_PRODUCTS_LOST));
				newDAL.setVal(VC.MAINTENANCE_PDC, svce.multiplyTwoValues(assetClaim.getVal(VC.C_DAMAGED_UNITS),
						cld_basic.getVal(VC.RECOVERY_COST)));
			}
		} else {
			// items
			if (assetType.getVal(VC.TYPE).equals(VC.codeValue_221)) {
				// inputs
				newDAL.setVal(VC.STORED_INP_DSTR, assetClaim.getVal(VC.C_DESTROYED_UNITS));
				newDAL.setVal(VC.LCU_STORED_INP_DSTR, svce.multiplyTwoValues(newDAL.getVal(VC.STORED_INP_DSTR),
						assetType.getVal(VC.REPLACEMENT_COST_UNIT)));
			}
			if (assetType.getVal(VC.TYPE).equals(VC.codeValue_222)) {
				// products
				dalLivestock.setVal(VC.OTHER_PRODUCTS_DSTR, assetClaim.getVal(VC.C_DESTROYED_UNITS));
				newDAL.setVal(VC.LCU_PRODUCTS_DSTR, svce.multiplyTwoValues(dalLivestock.getVal(VC.OTHER_PRODUCTS_DSTR),
						assetType.getVal(VC.REPLACEMENT_COST_UNIT)));
			}
		}
		Object obj1 = svce.sumTwoValues(newDAL.getVal(VC.LCU_STORED_INP_DSTR),
				dalLivestock.getVal(VC.LCU_ANIMALS_KILLED));
		Object obj2 = svce.sumTwoValues(newDAL.getVal(VC.LCU_PRODUCTS_DSTR), newDAL.getVal(VC.LCU_ASSETS_DAMAGE));

		newDAL.setVal(VC.LCU_TOTAL_DAMAGE, svce.sumTwoValues(obj1, obj2));
		newDAL.setVal(VC.LCU_TOTAL_LOSS,
				svce.sumTwoValues(newDAL.getVal(VC.LCU_PRODUCTION_LOSS), newDAL.getVal(VC.MAINTENANCE_PDC)));

		calculations.addDataItem(newDAL);
		calculations.addDataItem(dalLivestock);

		return calculations;
	}

	private DbDataArray calculateOnLevelAssetAquaculture(DbDataObject assetType, DbDataObject assetClaim,
			DbDataObject cld_basic, DbDataObject additional_cld, SvReader svr) throws Exception {
		SvCalculatorExpression svce = new SvCalculatorExpression();
		DbDataArray calculations = new DbDataArray();
		DbDataObject newDAL = new DbDataObject();
		DbDataObject dalAquaculture = new DbDataObject();
		dalAquaculture.setObjectType(SvReader.getTypeIdByName(VC.DAL_AQUACULTURE));
		newDAL.setObjectType(SvReader.getTypeIdByName(VC.DAL));
		new DALAquaculture().setAllValuesToZero(dalAquaculture);
		setAllValuesToZero(newDAL);

		if (assetType.getVal(VC.CATEGORY).equals(VC.codeValue_31)) {
			if (assetType.getVal(VC.TYPE).equals(VC.codeValue_313)) {
				// broodstock items calculation
				dalAquaculture.setVal(VC.SD_FISH_AND_PRODUCTS, assetClaim.getVal(VC.C_DESTROYED_UNITS));
				newDAL.setVal(VC.LCU_PRODUCTS_DSTR, svce.multiplyTwoValues(
						dalAquaculture.getVal(VC.SD_FISH_AND_PRODUCTS), assetType.getVal(VC.REPLACEMENT_COST_UNIT)));
			} else {
				if (!Objects.isNull(cld_basic)) {
					newDAL.setVal(VC.LCU_PRODUCTION_LOSS, svce.multiplyTwoValues(
							assetClaim.getVal(VC.C_DESTROYED_UNITS), assetType.getVal(VC.REPLACEMENT_COST_UNIT)));
					newDAL.setVal(VC.MAINTENANCE_PDC, svce.multiplyTwoValues(assetClaim.getVal(VC.C_DAMAGED_UNITS),
							cld_basic.getVal(VC.RECOVERY_COST)));
				}
			}
		} else {
			// items
			if (assetType.getVal(VC.TYPE).equals(VC.codeValue_321)) {
				// inputs
				newDAL.setVal(VC.STORED_INP_DSTR, assetClaim.getVal(VC.C_DESTROYED_UNITS));
				newDAL.setVal(VC.LCU_STORED_INP_DSTR, svce.multiplyTwoValues(newDAL.getVal(VC.STORED_INP_DSTR),
						assetType.getVal(VC.REPLACEMENT_COST_UNIT)));
			}
			if (assetType.getVal(VC.TYPE).equals(VC.codeValue_322)) {
				// products
				dalAquaculture.setVal(VC.SD_FISH_AND_PRODUCTS, assetClaim.getVal(VC.C_DESTROYED_UNITS));
				newDAL.setVal(VC.LCU_PRODUCTS_DSTR, svce.multiplyTwoValues(
						dalAquaculture.getVal(VC.SD_FISH_AND_PRODUCTS), assetType.getVal(VC.REPLACEMENT_COST_UNIT)));
			}
		}
		newDAL.setVal(VC.LCU_TOTAL_DAMAGE, svce.sumThreeValues(newDAL.getVal(VC.LCU_STORED_INP_DSTR),
				newDAL.getVal(VC.LCU_PRODUCTS_DSTR), newDAL.getVal(VC.LCU_ASSETS_DAMAGE)));
		newDAL.setVal(VC.LCU_TOTAL_LOSS,
				svce.sumTwoValues(newDAL.getVal(VC.LCU_PRODUCTION_LOSS), newDAL.getVal(VC.MAINTENANCE_PDC)));

		calculations.addDataItem(newDAL);
		calculations.addDataItem(dalAquaculture);
		return calculations;
	}

	private DbDataArray calculateOnLevelAssetFishery(DbDataObject assetType, DbDataObject assetClaim,
			DbDataObject cld_basic, DbDataObject additional_cld, SvReader svr) throws Exception {
		SvCalculatorExpression svce = new SvCalculatorExpression();
		DbDataArray calculations = new DbDataArray();
		DbDataObject newDAL = new DbDataObject();
		DbDataObject dalFishery = new DbDataObject();
		dalFishery.setObjectType(SvReader.getTypeIdByName(VC.DAL_FISHERIES));
		newDAL.setObjectType(SvReader.getTypeIdByName(VC.DAL));
		new DALFisheries().setAllValuesToZero(dalFishery);
		setAllValuesToZero(newDAL);

		if (assetType.getVal(VC.CATEGORY).equals(VC.codeValue_41)) {
			if (!Objects.isNull(cld_basic)) {
				if (!Objects.isNull(additional_cld)) {
					dalFishery.setVal(VC.DAYS_NO_EMBARKMENT, additional_cld.getVal(VC.DAYS_REDUCED_CAPTURE));
					dalFishery.setVal(VC.TONE_PRODUCTION_LOSS,
							svce.multiplyThreeValues(assetType.getVal(VC.REPLACEMENT_COST_UNIT),
									assetType.getVal(VC.CATCH_PER_DAY), dalFishery.getVal(VC.DAYS_NO_EMBARKMENT)));
				}
				newDAL.setVal(VC.MAINTENANCE_PDC, svce.multiplyTwoValues(assetClaim.getVal(VC.C_DAMAGED_UNITS),
						cld_basic.getVal(VC.RECOVERY_COST)));
			}
		} else {
			// items
			if (assetType.getVal(VC.TYPE).equals(VC.codeValue_421)) {
				// inputs
				newDAL.setVal(VC.STORED_INP_DSTR, assetClaim.getVal(VC.C_DESTROYED_UNITS));
				newDAL.setVal(VC.LCU_STORED_INP_DSTR, svce.multiplyTwoValues(newDAL.getVal(VC.STORED_INP_DSTR),
						assetType.getVal(VC.REPLACEMENT_COST_UNIT)));
			}
			if (assetType.getVal(VC.TYPE).equals(VC.codeValue_422)) {
				// products
				dalFishery.setVal(VC.SD_FISH_AND_PRODUCTS, assetClaim.getVal(VC.C_DESTROYED_UNITS));
				newDAL.setVal(VC.LCU_PRODUCTS_DSTR, svce.multiplyTwoValues(dalFishery.getVal(VC.SD_FISH_AND_PRODUCTS),
						assetType.getVal(VC.REPLACEMENT_COST_UNIT)));
			}
		}
		newDAL.setVal(VC.LCU_TOTAL_DAMAGE, svce.sumThreeValues(newDAL.getVal(VC.LCU_STORED_INP_DSTR),
				newDAL.getVal(VC.LCU_PRODUCTS_DSTR), newDAL.getVal(VC.LCU_ASSETS_DAMAGE)));
		newDAL.setVal(VC.LCU_TOTAL_LOSS,
				svce.sumTwoValues(newDAL.getVal(VC.LCU_PRODUCTION_LOSS), newDAL.getVal(VC.MAINTENANCE_PDC)));

		calculations.addDataItem(newDAL);
		calculations.addDataItem(dalFishery);
		return calculations;
	}

	private DbDataArray calculateOnLevelAssetForestry(DbDataObject assetType, DbDataObject assetClaim,
			DbDataObject cld_basic, DbDataObject additional_cld, SvReader svr) throws Exception {
		SvCalculatorExpression svce = new SvCalculatorExpression();
		DbDataArray calculations = new DbDataArray();
		DbDataObject newDAL = new DbDataObject();
		DbDataObject dalForestry = new DbDataObject();
		dalForestry.setObjectType(SvReader.getTypeIdByName(VC.DAL_FORESTRY));
		newDAL.setObjectType(SvReader.getTypeIdByName(VC.DAL));
		new DALForestry().setAllValuesToZero(dalForestry);
		setAllValuesToZero(newDAL);

		if (assetType.getVal(VC.CATEGORY).equals(VC.codeValue_51)) {
			if (!Objects.isNull(cld_basic)) {
				if (!Objects.isNull(additional_cld)) {
					dalForestry.setVal(VC.AREA_DSTR, assetClaim.getVal(VC.C_DESTROYED_UNITS));
					// dalForestry.setVal(VC.AGE_OF_TIMBER_STAND,
					// additional_cld.getVal(VC.AGE_TIMBER_STANDS));
					// dalForestry.setVal(VC.TIMBER_VOLUME,
					// additional_cld.getVal(VC.TIMBER_VOLUME));
					// dalForestry.setVal(VC.PRODUCTION_LOSS,
					// svce.multiplyTwoValues(dalForestry.getVal(VC.AREA_DSTR),
					// dalForestry.getVal(VC.TIMBER_VOLUME)));
					Object woodProductionLoss = svce.multiplyTwoValues(dalForestry.getVal(VC.PRODUCTION_LOSS),
							assetType.getVal(VC.REPLACEMENT_COST_UNIT)); // A=R*a

					BigDecimal i = new BigDecimal("0.3"); // rate
					BigDecimal n = new BigDecimal("60.0"); // age
					BigDecimal nmb_1 = new BigDecimal("1");
					Object b = svce.sumTwoValues(i, nmb_1);
					Object c = svce.substractTwoValues(n, nmb_1);
					Object B = svce.multiplyTwoValues(b, i);
					Object d = b;
					Object D = B;

					for (float loop1 = Float.parseFloat(c.toString()); loop1 < 0; loop1--) {
						d = svce.multiplyTwoValues(d, b);
					}

					for (float loop2 = Float.parseFloat(n.toString()); loop2 < 0; loop2--) {
						D = svce.multiplyTwoValues(D, B);
					}

					newDAL.setVal(VC.LCU_PRODUCTION_LOSS,
							svce.multiplyTwoValuesAndDivideOneValue(woodProductionLoss, B, D));
				}
				newDAL.setVal(VC.MAINTENANCE_PDC, svce.multiplyTwoValues(assetClaim.getVal(VC.C_DAMAGED_UNITS),
						cld_basic.getVal(VC.RECOVERY_COST)));
			}
		} else {
			// items
			if (assetType.getVal(VC.TYPE).equals(VC.codeValue_521)) {
				// inputs
				newDAL.setVal(VC.STORED_INP_DSTR, assetClaim.getVal(VC.C_DESTROYED_UNITS));
				newDAL.setVal(VC.LCU_STORED_INP_DSTR, svce.multiplyTwoValues(newDAL.getVal(VC.STORED_INP_DSTR),
						assetType.getVal(VC.REPLACEMENT_COST_UNIT)));
			}
			if (assetType.getVal(VC.TYPE).equals(VC.codeValue_522)) {
				// products
				dalForestry.setVal(VC.STORED_WOOD_DSTR, assetClaim.getVal(VC.C_DESTROYED_UNITS));
				newDAL.setVal(VC.LCU_PRODUCTS_DSTR, svce.multiplyTwoValues(dalForestry.getVal(VC.STORED_WOOD_DSTR),
						assetType.getVal(VC.REPLACEMENT_COST_UNIT)));
			}
		}
		newDAL.setVal(VC.LCU_TOTAL_DAMAGE, svce.sumThreeValues(newDAL.getVal(VC.LCU_STORED_INP_DSTR),
				newDAL.getVal(VC.LCU_PRODUCTS_DSTR), newDAL.getVal(VC.LCU_ASSETS_DAMAGE)));
		newDAL.setVal(VC.LCU_TOTAL_LOSS,
				svce.sumTwoValues(newDAL.getVal(VC.LCU_PRODUCTION_LOSS), newDAL.getVal(VC.MAINTENANCE_PDC)));

		calculations.addDataItem(newDAL);
		calculations.addDataItem(dalForestry);

		return calculations;
	}

	/**
	 * 3
	 */
	public void calculateByDisasterAndSubsectorOnLevelDisaster(DbDataArray allDALCalc, List<Long> disasterIds,
			DbReader dbr, DbWriter dbw, SvReader svr, SvWriter svw) throws Exception {
		for (Long l : disasterIds) {
			List<Long> claims = dbr.findAllClaimsInGivenDALCalcByDisasterId(allDALCalc, l, svr);
			for (Long claim_id : claims) {
				DbDataObject disasterClaim = svr.getObjectById(claim_id, SvReader.getTypeIdByName(VC.DISASTER_CLAIM),
						null);
				String region = VC.EMPTY_STRING;
				if (disasterClaim == null) {
					continue;
				}
				if (!Objects.isNull(disasterClaim.getVal(VC.LOCATION_OBJ_ID))) {
					DbDataObject location = svr.getObjectById(
							Long.parseLong(disasterClaim.getVal(VC.LOCATION_OBJ_ID).toString()),
							SvReader.getTypeIdByName(VC.LOCATION), null);
					if (!Objects.isNull(location)) {
						region = location.getVal(VC.LEVEL_2).toString();
					}
				}

				DbDataObject dal1 = setBasicValuesLevelDisaster(l, claim_id, VC.codeValue_3, VC.codeValue_1, region);
				DbDataObject dal2 = setBasicValuesLevelDisaster(l, claim_id, VC.codeValue_3, VC.codeValue_2, region);
				DbDataObject dal3 = setBasicValuesLevelDisaster(l, claim_id, VC.codeValue_3, VC.codeValue_3, region);
				DbDataObject dal4 = setBasicValuesLevelDisaster(l, claim_id, VC.codeValue_3, VC.codeValue_4, region);
				DbDataObject dal5 = setBasicValuesLevelDisaster(l, claim_id, VC.codeValue_3, VC.codeValue_5, region);
				DbDataObject dalCrops = new DbDataObject();
				dalCrops.setObjectType(SvReader.getTypeIdByName(VC.DAL_CROPS));
				DbDataObject dalLivestock = new DbDataObject();
				dalLivestock.setObjectType(SvReader.getTypeIdByName(VC.DAL_LIVESTOCK));
				DbDataObject dalAquaculture = new DbDataObject();
				dalAquaculture.setObjectType(SvReader.getTypeIdByName(VC.DAL_AQUACULTURE));
				DbDataObject dalFishery = new DbDataObject();
				dalFishery.setObjectType(SvReader.getTypeIdByName(VC.DAL_FISHERIES));
				DbDataObject dalForestry = new DbDataObject();
				dalForestry.setObjectType(SvReader.getTypeIdByName(VC.DAL_FORESTRY));
				setAllValuesToZero(dal1);
				setAllValuesToZero(dal2);
				setAllValuesToZero(dal3);
				setAllValuesToZero(dal4);
				setAllValuesToZero(dal5);
				new DALCrops().setAllValuesToZero(dalCrops);
				new DALLivestock().setAllValuesToZero(dalLivestock);
				new DALAquaculture().setAllValuesToZero(dalAquaculture);
				new DALFisheries().setAllValuesToZero(dalFishery);
				new DALForestry().setAllValuesToZero(dalForestry);

				List<Long> foundCalcIds = findDALCalcIdsByGivenDisasterId(allDALCalc, l, region, svr);
				if (!foundCalcIds.isEmpty()) {
					for (Long id : foundCalcIds) {
						DbDataArray dba = null;
						DbDataObject calculationDAL = svr.getObjectById(id, SvReader.getTypeIdByName(VC.DAL), null);
						if (!Objects.isNull(calculationDAL)) {
							String subsector = calculationDAL.getVal(VC.SUBSECTOR).toString();
							switch (subsector) {
							case VC.codeValue_1:
								dba = svr.getObjectsByParentId(calculationDAL.getObjectId(),
										SvReader.getTypeIdByName(VC.DAL_CROPS), null);
								if (dba.size() == 1) {
									dal1 = sumTwoDALCalc(dal1, calculationDAL);
									dalCrops = sumTwoCropsCalc(dalCrops, dba.get(0));
								}
								break;
							case VC.codeValue_2:
								dba = svr.getObjectsByParentId(calculationDAL.getObjectId(),
										SvReader.getTypeIdByName(VC.DAL_LIVESTOCK), null);
								if (dba.size() == 1) {
									dal2 = sumTwoDALCalc(dal2, calculationDAL);
									dalLivestock = sumTwoLivestockCalc(dalLivestock, dba.get(0));
								}
								break;
							case VC.codeValue_3:
								dba = svr.getObjectsByParentId(calculationDAL.getObjectId(),
										SvReader.getTypeIdByName(VC.DAL_AQUACULTURE), null);
								if (dba.size() == 1) {
									dal3 = sumTwoDALCalc(dal3, calculationDAL);
									dalAquaculture = sumTwoAquacultureCalc(dalAquaculture, dba.get(0));
								}
								break;
							case VC.codeValue_4:
								dba = svr.getObjectsByParentId(calculationDAL.getObjectId(),
										SvReader.getTypeIdByName(VC.DAL_FISHERIES), null);
								if (dba.size() == 1) {
									dal4 = sumTwoDALCalc(dal4, calculationDAL);
									dalFishery = sumTwoFisheryCalc(dalFishery, dba.get(0));
								}
								break;
							case VC.codeValue_5:
								dba = svr.getObjectsByParentId(calculationDAL.getObjectId(),
										SvReader.getTypeIdByName(VC.DAL_FORESTRY), null);
								if (dba.size() == 1) {
									dal5 = sumTwoDALCalc(dal5, calculationDAL);
									dalForestry = sumTwoForestryCalc(dalForestry, dba.get(0));
								}
								break;
							default:
								break;
							}
						}
					}
				}

				DbDataObject oldDAL1 = dbr.findDALCalculationObject(VC.codeValue_3, l, null, claim_id, VC.codeValue_1,
						region, svr);
				DbDataObject oldDAL2 = dbr.findDALCalculationObject(VC.codeValue_3, l, null, claim_id, VC.codeValue_2,
						region, svr);
				DbDataObject oldDAL3 = dbr.findDALCalculationObject(VC.codeValue_3, l, null, claim_id, VC.codeValue_3,
						region, svr);
				DbDataObject oldDAL4 = dbr.findDALCalculationObject(VC.codeValue_3, l, null, claim_id, VC.codeValue_4,
						region, svr);
				DbDataObject oldDAL5 = dbr.findDALCalculationObject(VC.codeValue_3, l, null, claim_id, VC.codeValue_5,
						region, svr);

				dbw.saveOrEditDALCalc(VC.codeValue_3, l, claim_id, VC.codeValue_1, region, oldDAL1, dal1, dalCrops, dbr,
						svr, svw);
				dbw.saveOrEditDALCalc(VC.codeValue_3, l, claim_id, VC.codeValue_2, region, oldDAL2, dal2, dalLivestock,
						dbr, svr, svw);
				dbw.saveOrEditDALCalc(VC.codeValue_3, l, claim_id, VC.codeValue_3, region, oldDAL3, dal3,
						dalAquaculture, dbr, svr, svw);
				dbw.saveOrEditDALCalc(VC.codeValue_3, l, claim_id, VC.codeValue_4, region, oldDAL4, dal4, dalFishery,
						dbr, svr, svw);
				dbw.saveOrEditDALCalc(VC.codeValue_3, l, claim_id, VC.codeValue_5, region, oldDAL5, dal5, dalForestry,
						dbr, svr, svw);

			} // end for loop region
		} // end for loop disaster
	}

	/**
	 * 7
	 */
	public void calculateTotalByDisasterClaimRegions(DbDataArray allDALCalc, List<Long> disasterIds, DbReader dbr,
			DbWriter dbw, SvReader svr, SvWriter svw) throws Exception {
		for (Long l : disasterIds) {

			List<String> regions = dbr.findAllRegionsInGivenDALCalcByDisasterId(allDALCalc, l, svr);
			for (String region : regions) {
				DbDataObject dal1 = setBasicValuesLevelDisasterClaimRegion(l, VC.codeValue_7, VC.codeValue_1, region);
				DbDataObject dal2 = setBasicValuesLevelDisasterClaimRegion(l, VC.codeValue_7, VC.codeValue_2, region);
				DbDataObject dal3 = setBasicValuesLevelDisasterClaimRegion(l, VC.codeValue_7, VC.codeValue_3, region);
				DbDataObject dal4 = setBasicValuesLevelDisasterClaimRegion(l, VC.codeValue_7, VC.codeValue_4, region);
				DbDataObject dal5 = setBasicValuesLevelDisasterClaimRegion(l, VC.codeValue_7, VC.codeValue_5, region);
				DbDataObject dalCrops = new DbDataObject();
				dalCrops.setObjectType(SvReader.getTypeIdByName(VC.DAL_CROPS));
				DbDataObject dalLivestock = new DbDataObject();
				dalLivestock.setObjectType(SvReader.getTypeIdByName(VC.DAL_LIVESTOCK));
				DbDataObject dalAquaculture = new DbDataObject();
				dalAquaculture.setObjectType(SvReader.getTypeIdByName(VC.DAL_AQUACULTURE));
				DbDataObject dalFishery = new DbDataObject();
				dalFishery.setObjectType(SvReader.getTypeIdByName(VC.DAL_FISHERIES));
				DbDataObject dalForestry = new DbDataObject();
				dalForestry.setObjectType(SvReader.getTypeIdByName(VC.DAL_FORESTRY));
				setAllValuesToZero(dal1);
				setAllValuesToZero(dal2);
				setAllValuesToZero(dal3);
				setAllValuesToZero(dal4);
				setAllValuesToZero(dal5);
				new DALCrops().setAllValuesToZero(dalCrops);
				new DALLivestock().setAllValuesToZero(dalLivestock);
				new DALAquaculture().setAllValuesToZero(dalAquaculture);
				new DALFisheries().setAllValuesToZero(dalFishery);
				new DALForestry().setAllValuesToZero(dalForestry);

				List<Long> foundCalcIds = findDALCalcIdsByGivenDisasterId(allDALCalc, l, region, svr);
				if (!foundCalcIds.isEmpty()) {
					for (Long id : foundCalcIds) {
						DbDataArray dba = null;
						DbDataObject calculationDAL = svr.getObjectById(id, SvReader.getTypeIdByName(VC.DAL), null);
						if (!Objects.isNull(calculationDAL)) {
							String subsector = calculationDAL.getVal(VC.SUBSECTOR).toString();
							switch (subsector) {
							case VC.codeValue_1:
								dba = svr.getObjectsByParentId(calculationDAL.getObjectId(),
										SvReader.getTypeIdByName(VC.DAL_CROPS), null);
								if (dba.size() == 1) {
									dal1 = sumTwoDALCalc(dal1, calculationDAL);
									dalCrops = sumTwoCropsCalc(dalCrops, dba.get(0));
								}
								break;
							case VC.codeValue_2:
								dba = svr.getObjectsByParentId(calculationDAL.getObjectId(),
										SvReader.getTypeIdByName(VC.DAL_LIVESTOCK), null);
								if (dba.size() == 1) {
									dal2 = sumTwoDALCalc(dal2, calculationDAL);
									dalLivestock = sumTwoLivestockCalc(dalLivestock, dba.get(0));
								}
								break;
							case VC.codeValue_3:
								dba = svr.getObjectsByParentId(calculationDAL.getObjectId(),
										SvReader.getTypeIdByName(VC.DAL_AQUACULTURE), null);
								if (dba.size() == 1) {
									dal3 = sumTwoDALCalc(dal3, calculationDAL);
									dalAquaculture = sumTwoAquacultureCalc(dalAquaculture, dba.get(0));
								}
								break;
							case VC.codeValue_4:
								dba = svr.getObjectsByParentId(calculationDAL.getObjectId(),
										SvReader.getTypeIdByName(VC.DAL_FISHERIES), null);
								if (dba.size() == 1) {
									dal4 = sumTwoDALCalc(dal4, calculationDAL);
									dalFishery = sumTwoFisheryCalc(dalFishery, dba.get(0));
								}
								break;
							case VC.codeValue_5:
								dba = svr.getObjectsByParentId(calculationDAL.getObjectId(),
										SvReader.getTypeIdByName(VC.DAL_FORESTRY), null);
								if (dba.size() == 1) {
									dal5 = sumTwoDALCalc(dal5, calculationDAL);
									dalForestry = sumTwoForestryCalc(dalForestry, dba.get(0));
								}
								break;
							default:
								break;
							}
						}
					}
				}

				DbDataObject oldDAL1 = dbr.findDALCalculationObject(VC.codeValue_7, l, null, null, VC.codeValue_1,
						region, svr);
				DbDataObject oldDAL2 = dbr.findDALCalculationObject(VC.codeValue_7, l, null, null, VC.codeValue_2,
						region, svr);
				DbDataObject oldDAL3 = dbr.findDALCalculationObject(VC.codeValue_7, l, null, null, VC.codeValue_3,
						region, svr);
				DbDataObject oldDAL4 = dbr.findDALCalculationObject(VC.codeValue_7, l, null, null, VC.codeValue_4,
						region, svr);
				DbDataObject oldDAL5 = dbr.findDALCalculationObject(VC.codeValue_7, l, null, null, VC.codeValue_5,
						region, svr);

				dbw.saveOrEditDALCalc(VC.codeValue_7, l, null, VC.codeValue_1, region, oldDAL1, dal1, dalCrops, dbr,
						svr, svw);
				dbw.saveOrEditDALCalc(VC.codeValue_7, l, null, VC.codeValue_2, region, oldDAL2, dal2, dalLivestock, dbr,
						svr, svw);
				dbw.saveOrEditDALCalc(VC.codeValue_7, l, null, VC.codeValue_3, region, oldDAL3, dal3, dalAquaculture,
						dbr, svr, svw);
				dbw.saveOrEditDALCalc(VC.codeValue_7, l, null, VC.codeValue_4, region, oldDAL4, dal4, dalFishery, dbr,
						svr, svw);
				dbw.saveOrEditDALCalc(VC.codeValue_7, l, null, VC.codeValue_5, region, oldDAL5, dal5, dalForestry, dbr,
						svr, svw);

			} // end for loop region
		} // end for loop disaster
	}

	/*
	 * @Deprecated public void calculateTotalByDisaster(List<Long> disasterIds,
	 * DbReader dbr, DbWriter dbw, SvReader svr, SvWriter svw) throws Exception {
	 * 
	 * for (Long l : disasterIds) { DbDataObject dal1 =
	 * setBasicValuesLevelDisasterTotal(l, VC.codeValue_7, VC.codeValue_1);
	 * DbDataObject dal2 = setBasicValuesLevelDisasterTotal(l, VC.codeValue_7,
	 * VC.codeValue_2); DbDataObject dal3 = setBasicValuesLevelDisasterTotal(l,
	 * VC.codeValue_7, VC.codeValue_3); DbDataObject dal4 =
	 * setBasicValuesLevelDisasterTotal(l, VC.codeValue_7, VC.codeValue_4);
	 * DbDataObject dal5 = setBasicValuesLevelDisasterTotal(l, VC.codeValue_7,
	 * VC.codeValue_5); DbDataObject dalCrops = new DbDataObject();
	 * dalCrops.setObjectType(SvReader.getTypeIdByName(VC.DAL_CROPS)); DbDataObject
	 * dalLivestock = new DbDataObject();
	 * dalLivestock.setObjectType(SvReader.getTypeIdByName(VC.DAL_LIVESTOCK));
	 * DbDataObject dalAquaculture = new DbDataObject();
	 * dalAquaculture.setObjectType(SvReader.getTypeIdByName(VC.DAL_AQUACULTURE));
	 * DbDataObject dalFishery = new DbDataObject();
	 * dalFishery.setObjectType(SvReader.getTypeIdByName(VC.DAL_FISHERIES));
	 * DbDataObject dalForestry = new DbDataObject();
	 * dalForestry.setObjectType(SvReader.getTypeIdByName(VC.DAL_FORESTRY));
	 * setAllValuesToZero(dal1); setAllValuesToZero(dal2); setAllValuesToZero(dal3);
	 * setAllValuesToZero(dal4); setAllValuesToZero(dal5); new
	 * DALCrops().setAllValuesToZero(dalCrops); new
	 * DALLivestock().setAllValuesToZero(dalLivestock); new
	 * DALAquaculture().setAllValuesToZero(dalAquaculture); new
	 * DALFisheries().setAllValuesToZero(dalFishery); new
	 * DALForestry().setAllValuesToZero(dalForestry);
	 * 
	 * DbDataArray dalCalcs = dbr.findDALCalculationsByDisaster(VC.codeValue_3, l,
	 * svr); for (DbDataObject dalCalc : dalCalcs.getItems()) { String subsector =
	 * dalCalc.getVal(VC.SUBSECTOR).toString(); DbDataArray dba = new DbDataArray();
	 * switch (subsector) { case VC.codeValue_1: dba =
	 * svr.getObjectsByParentId(dalCalc.getObjectId(),
	 * SvReader.getTypeIdByName(VC.DAL_CROPS), null); if (dba.size() == 1) { dal1 =
	 * sumTwoDALCalc(dal1, dalCalc); dalCrops = sumTwoCropsCalc(dalCrops,
	 * dba.get(0)); } break; case VC.codeValue_2: dba =
	 * svr.getObjectsByParentId(dalCalc.getObjectId(),
	 * SvReader.getTypeIdByName(VC.DAL_LIVESTOCK), null); if (dba.size() == 1) {
	 * dal2 = sumTwoDALCalc(dal2, dalCalc); dalLivestock =
	 * sumTwoLivestockCalc(dalLivestock, dba.get(0)); } break; case VC.codeValue_3:
	 * dba = svr.getObjectsByParentId(dalCalc.getObjectId(),
	 * SvReader.getTypeIdByName(VC.DAL_AQUACULTURE), null); if (dba.size() == 1) {
	 * dal3 = sumTwoDALCalc(dal3, dalCalc); dalAquaculture =
	 * sumTwoAquacultureCalc(dalAquaculture, dba.get(0)); } break; case
	 * VC.codeValue_4: dba = svr.getObjectsByParentId(dalCalc.getObjectId(),
	 * SvReader.getTypeIdByName(VC.DAL_FISHERIES), null); if (dba.size() == 1) {
	 * dal4 = sumTwoDALCalc(dal4, dalCalc); dalFishery =
	 * sumTwoFisheryCalc(dalFishery, dba.get(0)); } break; case VC.codeValue_5: dba
	 * = svr.getObjectsByParentId(dalCalc.getObjectId(),
	 * SvReader.getTypeIdByName(VC.DAL_FORESTRY), null); if (dba.size() == 1) { dal5
	 * = sumTwoDALCalc(dal5, dalCalc); dalForestry = sumTwoForestryCalc(dalForestry,
	 * dba.get(0)); } break; default: break; } }
	 * 
	 * DbDataObject oldDAL1 = dbr.findDALCalculationObject(VC.codeValue_7, l, null,
	 * VC.codeValue_1, null, svr); DbDataObject oldDAL2 =
	 * dbr.findDALCalculationObject(VC.codeValue_7, l, null, VC.codeValue_2, null,
	 * svr); DbDataObject oldDAL3 = dbr.findDALCalculationObject(VC.codeValue_7, l,
	 * null, VC.codeValue_3, null, svr); DbDataObject oldDAL4 =
	 * dbr.findDALCalculationObject(VC.codeValue_7, l, null, VC.codeValue_4, null,
	 * svr); DbDataObject oldDAL5 = dbr.findDALCalculationObject(VC.codeValue_7, l,
	 * null, VC.codeValue_5, null, svr);
	 * 
	 * dbw.saveOrEditDALCalc(VC.codeValue_7, l, VC.codeValue_1, null, oldDAL1, dal1,
	 * dalCrops, dbr, svr, svw); dbw.saveOrEditDALCalc(VC.codeValue_7, l,
	 * VC.codeValue_2, null, oldDAL2, dal2, dalLivestock, dbr, svr, svw);
	 * dbw.saveOrEditDALCalc(VC.codeValue_7, l, VC.codeValue_3, null, oldDAL3, dal3,
	 * dalAquaculture, dbr, svr, svw); dbw.saveOrEditDALCalc(VC.codeValue_7, l,
	 * VC.codeValue_4, null, oldDAL4, dal4, dalFishery, dbr, svr, svw);
	 * dbw.saveOrEditDALCalc(VC.codeValue_7, l, VC.codeValue_5, null, oldDAL5, dal5,
	 * dalForestry, dbr, svr, svw);
	 * 
	 * } // end for loop disaster
	 * 
	 * }
	 */

	/*
	 * public void calculateTotalByYear(List<Long> disasterIds, DbReader dbr,
	 * DbWriter dbw, SvReader svr, SvWriter svw) throws Exception { DbDataObject
	 * dal1 = setBasicValuesLevelDisasterTotal(null, VC.codeValue_7,
	 * VC.codeValue_1); DbDataObject dal2 = setBasicValuesLevelDisasterTotal(null,
	 * VC.codeValue_7, VC.codeValue_2); DbDataObject dal3 =
	 * setBasicValuesLevelDisasterTotal(null, VC.codeValue_7, VC.codeValue_3);
	 * DbDataObject dal4 = setBasicValuesLevelDisasterTotal(null, VC.codeValue_7,
	 * VC.codeValue_4); DbDataObject dal5 = setBasicValuesLevelDisasterTotal(null,
	 * VC.codeValue_7, VC.codeValue_5); DbDataObject dalCrops = new DbDataObject();
	 * dalCrops.setObjectType(SvReader.getTypeIdByName(VC.DAL_CROPS)); DbDataObject
	 * dalLivestock = new DbDataObject();
	 * dalLivestock.setObjectType(SvReader.getTypeIdByName(VC.DAL_LIVESTOCK));
	 * DbDataObject dalAquaculture = new DbDataObject();
	 * dalAquaculture.setObjectType(SvReader.getTypeIdByName(VC.DAL_AQUACULTURE));
	 * DbDataObject dalFishery = new DbDataObject();
	 * dalFishery.setObjectType(SvReader.getTypeIdByName(VC.DAL_FISHERIES));
	 * DbDataObject dalForestry = new DbDataObject();
	 * dalForestry.setObjectType(SvReader.getTypeIdByName(VC.DAL_FORESTRY));
	 * setAllValuesToZero(dal1); setAllValuesToZero(dal2); setAllValuesToZero(dal3);
	 * setAllValuesToZero(dal4); setAllValuesToZero(dal5); new
	 * DALCrops().setAllValuesToZero(dalCrops); new
	 * DALLivestock().setAllValuesToZero(dalLivestock); new
	 * DALAquaculture().setAllValuesToZero(dalAquaculture); new
	 * DALFisheries().setAllValuesToZero(dalFishery); new
	 * DALForestry().setAllValuesToZero(dalForestry);
	 * 
	 * for (Long l : disasterIds) { DbDataArray dalCalcs =
	 * dbr.findDALCalculationsByDisaster(VC.codeValue_7, l, svr); for (DbDataObject
	 * dalCalc : dalCalcs.getItems()) { String subsector =
	 * dalCalc.getVal(VC.SUBSECTOR).toString(); DbDataArray dba = new DbDataArray();
	 * switch (subsector) { case VC.codeValue_1: dba =
	 * svr.getObjectsByParentId(dalCalc.getObjectId(),
	 * SvReader.getTypeIdByName(VC.DAL_CROPS), null); if (dba.size() == 1) { dal1 =
	 * sumTwoDALCalc(dal1, dalCalc); dalCrops = sumTwoCropsCalc(dalCrops,
	 * dba.get(0)); } break; case VC.codeValue_2: dba =
	 * svr.getObjectsByParentId(dalCalc.getObjectId(),
	 * SvReader.getTypeIdByName(VC.DAL_LIVESTOCK), null); if (dba.size() == 1) {
	 * dal2 = sumTwoDALCalc(dal2, dalCalc); dalLivestock =
	 * sumTwoLivestockCalc(dalLivestock, dba.get(0)); } break; case VC.codeValue_3:
	 * dba = svr.getObjectsByParentId(dalCalc.getObjectId(),
	 * SvReader.getTypeIdByName(VC.DAL_AQUACULTURE), null); if (dba.size() == 1) {
	 * dal3 = sumTwoDALCalc(dal3, dalCalc); dalAquaculture =
	 * sumTwoAquacultureCalc(dalAquaculture, dba.get(0)); } break; case
	 * VC.codeValue_4: dba = svr.getObjectsByParentId(dalCalc.getObjectId(),
	 * SvReader.getTypeIdByName(VC.DAL_FISHERIES), null); if (dba.size() == 1) {
	 * dal4 = sumTwoDALCalc(dal4, dalCalc); dalFishery =
	 * sumTwoFisheryCalc(dalFishery, dba.get(0)); } break; case VC.codeValue_5: dba
	 * = svr.getObjectsByParentId(dalCalc.getObjectId(),
	 * SvReader.getTypeIdByName(VC.DAL_FORESTRY), null); if (dba.size() == 1) { dal5
	 * = sumTwoDALCalc(dal5, dalCalc); dalForestry = sumTwoForestryCalc(dalForestry,
	 * dba.get(0)); } break; default: break; } } } // end for loop disaster
	 * 
	 * DbDataObject oldDAL1 = dbr.findDALCalculationObject(VC.codeValue_7, null,
	 * null, VC.codeValue_1, null, svr); DbDataObject oldDAL2 =
	 * dbr.findDALCalculationObject(VC.codeValue_7, null, null, VC.codeValue_2,
	 * null, svr); DbDataObject oldDAL3 =
	 * dbr.findDALCalculationObject(VC.codeValue_7, null, null, VC.codeValue_3,
	 * null, svr); DbDataObject oldDAL4 =
	 * dbr.findDALCalculationObject(VC.codeValue_7, null, null, VC.codeValue_4,
	 * null, svr); DbDataObject oldDAL5 =
	 * dbr.findDALCalculationObject(VC.codeValue_7, null, null, VC.codeValue_5,
	 * null, svr);
	 * 
	 * dbw.saveOrEditDALCalc(VC.codeValue_7, null, VC.codeValue_1, null, oldDAL1,
	 * dal1, dalCrops, dbr, svr, svw); dbw.saveOrEditDALCalc(VC.codeValue_7, null,
	 * VC.codeValue_2, null, oldDAL2, dal2, dalLivestock, dbr, svr, svw);
	 * dbw.saveOrEditDALCalc(VC.codeValue_7, null, VC.codeValue_3, null, oldDAL3,
	 * dal3, dalAquaculture, dbr, svr, svw); dbw.saveOrEditDALCalc(VC.codeValue_7,
	 * null, VC.codeValue_4, null, oldDAL4, dal4, dalFishery, dbr, svr, svw);
	 * dbw.saveOrEditDALCalc(VC.codeValue_7, null, VC.codeValue_5, null, oldDAL5,
	 * dal5, dalForestry, dbr, svr, svw);
	 * 
	 * }
	 */

	private DbDataObject sumTwoCropsCalc(DbDataObject dalCrops, DbDataObject dbo) throws Exception {
		SvCalculatorExpression svce = new SvCalculatorExpression();
		dalCrops.setVal(VC.SOD_CROPS, svce.sumTwoValues(dalCrops.getVal(VC.SOD_CROPS), dbo.getVal(VC.SOD_CROPS)));
		dalCrops.setVal(VC.LCU_SOD_CROPS,
				svce.sumTwoValues(dalCrops.getVal(VC.LCU_SOD_CROPS), dbo.getVal(VC.LCU_SOD_CROPS)));
		dalCrops.setVal(VC.REPLACEMENT_VALUE,
				svce.sumTwoValues(dalCrops.getVal(VC.REPLACEMENT_VALUE), dbo.getVal(VC.REPLACEMENT_VALUE)));
		dalCrops.setVal(VC.SID_SEEDS, svce.sumTwoValues(dalCrops.getVal(VC.SID_SEEDS), dbo.getVal(VC.SID_SEEDS)));
		dalCrops.setVal(VC.SID_FERTILIZER,
				svce.sumTwoValues(dalCrops.getVal(VC.SID_FERTILIZER), dbo.getVal(VC.SID_FERTILIZER)));
		dalCrops.setVal(VC.SID_PESTICIDES,
				svce.sumTwoValues(dalCrops.getVal(VC.SID_PESTICIDES), dbo.getVal(VC.SID_PESTICIDES)));
		dalCrops.setVal(VC.AREA_FULLY_DSTR,
				svce.sumTwoValues(dalCrops.getVal(VC.AREA_FULLY_DSTR), dbo.getVal(VC.AREA_FULLY_DSTR)));
		dalCrops.setVal(VC.AREA_PARTIALLY_DSTR,
				svce.sumTwoValues(dalCrops.getVal(VC.AREA_PARTIALLY_DSTR), dbo.getVal(VC.AREA_PARTIALLY_DSTR)));
		dalCrops.setVal(VC.YIELD_LOSS, svce.sumTwoValues(dalCrops.getVal(VC.YIELD_LOSS), dbo.getVal(VC.YIELD_LOSS)));
		dalCrops.setVal(VC.TONE_LOSS_PRODUCTION,
				svce.sumTwoValues(dalCrops.getVal(VC.TONE_LOSS_PRODUCTION), dbo.getVal(VC.TONE_LOSS_PRODUCTION)));
		/*
		 * dalCrops.setVal(VC.REPLACEMENT_COST,
		 * svce.sumTwoValues(dalCrops.getVal(VC.REPLACEMENT_COST),
		 * dbo.getVal(VC.REPLACEMENT_COST)));
		 */
		return dalCrops;
	}

	private DbDataObject sumTwoLivestockCalc(DbDataObject dalLivestock, DbDataObject dbo) throws Exception {
		SvCalculatorExpression svce = new SvCalculatorExpression();
		dalLivestock.setVal(VC.ANIMALS_KILLED,
				svce.sumTwoValues(dalLivestock.getVal(VC.ANIMALS_KILLED), dbo.getVal(VC.ANIMALS_KILLED)));
		dalLivestock.setVal(VC.AVERAGE_WEIGHT_DEAD,
				svce.sumTwoValues(dalLivestock.getVal(VC.AVERAGE_WEIGHT_DEAD), dbo.getVal(VC.AVERAGE_WEIGHT_DEAD)));
		dalLivestock.setVal(VC.LCU_ANIMALS_KILLED,
				svce.sumTwoValues(dalLivestock.getVal(VC.LCU_ANIMALS_KILLED), dbo.getVal(VC.LCU_ANIMALS_KILLED)));
		dalLivestock.setVal(VC.STORED_MEAT_DSTR,
				svce.sumTwoValues(dalLivestock.getVal(VC.STORED_MEAT_DSTR), dbo.getVal(VC.STORED_MEAT_DSTR)));
		dalLivestock.setVal(VC.STORED_MILK_DSTR,
				svce.sumTwoValues(dalLivestock.getVal(VC.STORED_MILK_DSTR), dbo.getVal(VC.STORED_MILK_DSTR)));
		dalLivestock.setVal(VC.OTHER_PRODUCTS_DSTR,
				svce.sumTwoValues(dalLivestock.getVal(VC.OTHER_PRODUCTS_DSTR), dbo.getVal(VC.OTHER_PRODUCTS_DSTR)));
		dalLivestock.setVal(VC.ANIMALS_INJURED,
				svce.sumTwoValues(dalLivestock.getVal(VC.ANIMALS_INJURED), dbo.getVal(VC.ANIMALS_INJURED)));
		dalLivestock.setVal(VC.MEAT_PRODUCTION_LOST,
				svce.sumTwoValues(dalLivestock.getVal(VC.MEAT_PRODUCTION_LOST), dbo.getVal(VC.MEAT_PRODUCTION_LOST)));
		dalLivestock.setVal(VC.MILK_PRODUCTION_LOST,
				svce.sumTwoValues(dalLivestock.getVal(VC.MILK_PRODUCTION_LOST), dbo.getVal(VC.MILK_PRODUCTION_LOST)));
		dalLivestock.setVal(VC.OTHER_PRODUCTS_LOST,
				svce.sumTwoValues(dalLivestock.getVal(VC.OTHER_PRODUCTS_LOST), dbo.getVal(VC.OTHER_PRODUCTS_LOST)));
		return dalLivestock;
	}

	private DbDataObject sumTwoForestryCalc(DbDataObject dalForestry, DbDataObject dbo) throws Exception {
		SvCalculatorExpression svce = new SvCalculatorExpression();
		dalForestry.setVal(VC.STORED_WOOD_DSTR,
				svce.sumTwoValues(dalForestry.getVal(VC.STORED_WOOD_DSTR), dbo.getVal(VC.STORED_WOOD_DSTR)));
		dalForestry.setVal(VC.OTHER_PRODUCTS_DSTR,
				svce.sumTwoValues(dalForestry.getVal(VC.OTHER_PRODUCTS_DSTR), dbo.getVal(VC.OTHER_PRODUCTS_DSTR)));
		dalForestry.setVal(VC.MASHINERY_DAMAGE,
				svce.sumTwoValues(dalForestry.getVal(VC.MASHINERY_DAMAGE), dbo.getVal(VC.MASHINERY_DAMAGE)));
		dalForestry.setVal(VC.REPLACEMENT_PRICE,
				svce.sumTwoValues(dalForestry.getVal(VC.REPLACEMENT_PRICE), dbo.getVal(VC.REPLACEMENT_PRICE)));
		dalForestry.setVal(VC.AREA_DSTR, svce.sumTwoValues(dalForestry.getVal(VC.AREA_DSTR), dbo.getVal(VC.AREA_DSTR)));
		/*
		 * dalForestry.setVal(VC.AGE_OF_TIMBER_STAND,
		 * svce.sumTwoValues(dalForestry.getVal(VC.AGE_OF_TIMBER_STAND),
		 * dbo.getVal(VC.AGE_OF_TIMBER_STAND))); dalForestry.setVal(VC.TIMBER_VOLUME,
		 * svce.sumTwoValues(dalForestry.getVal(VC.TIMBER_VOLUME),
		 * dbo.getVal(VC.TIMBER_VOLUME)));
		 */
		dalForestry.setVal(VC.PRODUCTION_LOSS,
				svce.sumTwoValues(dalForestry.getVal(VC.PRODUCTION_LOSS), dbo.getVal(VC.PRODUCTION_LOSS)));
		return dalForestry;
	}

	private DbDataObject sumTwoFisheryCalc(DbDataObject dalFishery, DbDataObject dbo) throws Exception {
		SvCalculatorExpression svce = new SvCalculatorExpression();
		dalFishery.setVal(VC.SD_FISH_AND_PRODUCTS,
				svce.sumTwoValues(dalFishery.getVal(VC.SD_FISH_AND_PRODUCTS), dbo.getVal(VC.SD_FISH_AND_PRODUCTS)));
		dalFishery.setVal(VC.FSHNG_BOATS_DSTR_LSP,
				svce.sumTwoValues(dalFishery.getVal(VC.FSHNG_BOATS_DSTR_LSP), dbo.getVal(VC.FSHNG_BOATS_DSTR_LSP)));
		dalFishery.setVal(VC.FSHNG_BOATS_DSTR_SSP,
				svce.sumTwoValues(dalFishery.getVal(VC.FSHNG_BOATS_DSTR_SSP), dbo.getVal(VC.FSHNG_BOATS_DSTR_SSP)));
		dalFishery.setVal(VC.AVERAGE_DAILY_FCPB,
				svce.sumTwoValues(dalFishery.getVal(VC.AVERAGE_DAILY_FCPB), dbo.getVal(VC.AVERAGE_DAILY_FCPB)));
		dalFishery.setVal(VC.DAYS_NO_EMBARKMENT,
				svce.sumTwoValues(dalFishery.getVal(VC.DAYS_NO_EMBARKMENT), dbo.getVal(VC.DAYS_NO_EMBARKMENT)));
		dalFishery.setVal(VC.TONE_PRODUCTION_LOSS,
				svce.sumTwoValues(dalFishery.getVal(VC.TONE_PRODUCTION_LOSS), dbo.getVal(VC.TONE_PRODUCTION_LOSS)));
		return dalFishery;
	}

	private DbDataObject sumTwoAquacultureCalc(DbDataObject dalAquaculture, DbDataObject dbo) throws Exception {
		SvCalculatorExpression svce = new SvCalculatorExpression();
		dalAquaculture.setVal(VC.SD_FISH_AND_PRODUCTS,
				svce.sumTwoValues(dalAquaculture.getVal(VC.SD_FISH_AND_PRODUCTS), dbo.getVal(VC.SD_FISH_AND_PRODUCTS)));
		dalAquaculture.setVal(VC.LPF_LB_PENS_TANKS,
				svce.sumTwoValues(dalAquaculture.getVal(VC.LPF_LB_PENS_TANKS), dbo.getVal(VC.LPF_LB_PENS_TANKS)));
		dalAquaculture.setVal(VC.LPF_LB_PONDS,
				svce.sumTwoValues(dalAquaculture.getVal(VC.LPF_LB_PONDS), dbo.getVal(VC.LPF_LB_PONDS)));
		dalAquaculture.setVal(VC.LPF_WS_CAGES_PENS,
				svce.sumTwoValues(dalAquaculture.getVal(VC.LPF_WS_CAGES_PENS), dbo.getVal(VC.LPF_WS_CAGES_PENS)));
		return dalAquaculture;
	}

	private DbDataObject sumTwoDALCalc(DbDataObject dal, DbDataObject dbo) throws Exception {
		SvCalculatorExpression svce = new SvCalculatorExpression();
		dal.setVal(VC.STORED_INP_DSTR,
				svce.sumTwoValues(dal.getVal(VC.STORED_INP_DSTR), dbo.getVal(VC.STORED_INP_DSTR)));
		dal.setVal(VC.LCU_STORED_INP_DSTR,
				svce.sumTwoValues(dal.getVal(VC.LCU_STORED_INP_DSTR), dbo.getVal(VC.LCU_STORED_INP_DSTR)));
		dal.setVal(VC.LCU_PRODUCTS_DSTR,
				svce.sumTwoValues(dal.getVal(VC.LCU_PRODUCTS_DSTR), dbo.getVal(VC.LCU_PRODUCTS_DSTR)));
		dal.setVal(VC.LCU_ASSETS_DAMAGE,
				svce.sumTwoValues(dal.getVal(VC.LCU_ASSETS_DAMAGE), dbo.getVal(VC.LCU_ASSETS_DAMAGE)));
		dal.setVal(VC.LCU_TOTAL_DAMAGE,
				svce.sumTwoValues(dal.getVal(VC.LCU_TOTAL_DAMAGE), dbo.getVal(VC.LCU_TOTAL_DAMAGE)));
		dal.setVal(VC.LCU_PRODUCTION_LOSS,
				svce.sumTwoValues(dal.getVal(VC.LCU_PRODUCTION_LOSS), dbo.getVal(VC.LCU_PRODUCTION_LOSS)));
		dal.setVal(VC.MAINTENANCE_PDC,
				svce.sumTwoValues(dal.getVal(VC.MAINTENANCE_PDC), dbo.getVal(VC.MAINTENANCE_PDC)));
		dal.setVal(VC.LCU_TOTAL_LOSS, svce.sumTwoValues(dal.getVal(VC.LCU_TOTAL_LOSS), dbo.getVal(VC.LCU_TOTAL_LOSS)));
		return dal;
	}

	private List<Long> findDALCalcIdsByGivenDisasterId(DbDataArray allDALCalc, Long l, String region, SvReader svr) {
		List<Long> dalIds = new ArrayList<>();

		for (DbDataObject obj : allDALCalc.getItems()) {
			if (!Objects.isNull(obj.getVal(VC.DISASTER_ID)) && !Objects.isNull(obj.getVal(VC.REGION))) {
				if (obj.getVal(VC.DISASTER_ID).equals(l) && obj.getVal(VC.REGION).equals(region)) {
					dalIds.add(obj.getObjectId());
				}
			}
		}
		return dalIds;
	}

	public DbDataObject calculateTotalDAL(DbDataArray dalCalcs7, SvReader svr, SvWriter svw) throws Exception {
		DbDataObject total = new DbDataObject();
		total.setObjectType(SvReader.getTypeIdByName(VC.DAL));
		setAllValuesToZero(total);

		for (DbDataObject dbo : dalCalcs7.getItems()) {
			total = sumTwoDALCalc(total, dbo);
		}
		return total;
	}

}