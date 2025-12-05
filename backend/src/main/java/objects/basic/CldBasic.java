package objects.basic;

import java.util.ArrayList;
import java.util.List;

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

public class CldBasic {

	static final Logger log4j = LogManager.getLogger(CldBasic.class.getName());
	public long asset_type_id;
	public long current_asset_claim_id;
	public String subsector;
	public float yield_reduction;
	public float recovery_cost;
	public float return_revenue;
	public boolean is_replant_possible;
	public float yrs_until_productive;
	public float yrs_until_recover;
	public float avg_weight_dead;
	public float days_reduced_capture;
	public float age_timber_stands;
	public float timber_volume;
	public float replanting_cost;
	public String cld_id;
	public float c_damaged_units;
	public float c_destroyed_units;
	public float broodstock_units_lost;
	public float repair_cost;
	public float replacement_cost;
	public float std_annual_income;
	public float replanted_income;
	public float time_units_future;
	public float future_reduct_avg;
	public float affected_area;
	public float decrease_share;
	public float replanting_index;
	public float replanting_index_cost;
	public float harvest_value;
	public float years_of_reduction;

	static DbDataObject setCLDValues(DbDataObject obj, CldBasic CldBasic) {
		obj.setParentId(CldBasic.current_asset_claim_id);
		obj.setVal(VC.ASSET_TYPE_ID, CldBasic.asset_type_id);
		obj.setVal(VC.SUBSECTOR, CldBasic.subsector);
		obj.setVal(VC.YIELD_REDUCTION, CldBasic.yield_reduction);
		obj.setVal(VC.RECOVERY_COST, CldBasic.recovery_cost);
		obj.setVal(VC.RETURN_REVENUE, CldBasic.return_revenue);
		obj.setVal(VC.REPLACEMENT_COST, CldBasic.replacement_cost);
		obj.setVal(VC.STD_ANNUAL_INCOME, CldBasic.std_annual_income);
		return obj;
	}

	static DbDataObject setCLDCropsAnnual(DbDataObject obj, CldBasic CldBasic) {
		obj.setVal(VC.IS_REPLANT_POSSIBLE, CldBasic.is_replant_possible);
		// obj.setVal(VC.REPLANTING_COST, CldBasic.replanting_cost);
		obj.setVal(VC.REPLANTED_INCOME, CldBasic.replanted_income);
		return obj;
	}

	static DbDataObject setCLDCropsPerennial(DbDataObject obj, CldBasic CldBasic) {
		obj.setVal(VC.YRS_UNTIL_PRODUCTIVE, CldBasic.yrs_until_productive);
		obj.setVal(VC.YRS_UNTIL_RECOVER, CldBasic.yrs_until_recover);
		// obj.setVal(VC.REPLANTING_COST, CldBasic.replanting_cost);
		return obj;
	}

	static DbDataObject setCLDLivestock(DbDataObject obj, CldBasic CldBasic) {
		obj.setVal(VC.AVG_WEIGHT_DEAD, CldBasic.avg_weight_dead);
		return obj;
	}

	static DbDataObject setCLDForestry(DbDataObject obj, CldBasic CldBasic) {
		obj.setVal(VC.AFFECTED_AREA, CldBasic.affected_area);
		obj.setVal(VC.DECREASE_SHARE, CldBasic.decrease_share);
		obj.setVal(VC.REPLANTING_INDEX, CldBasic.replanting_index);
		obj.setVal(VC.REPLANTING_INDEX_COST, CldBasic.replanting_index_cost);
		obj.setVal(VC.HARVEST_VALUE, CldBasic.harvest_value);
		obj.setVal(VC.YEARS_OF_REDUCTION, CldBasic.years_of_reduction);
		return obj;
	}

	static DbDataObject setCLDAquaculture(DbDataObject obj, CldBasic CldBasic) {
		obj.setVal(VC.BROODSTOCK_UNITS_LOST, CldBasic.broodstock_units_lost);
		return obj;
	}

	static DbDataObject setCLDFishery(DbDataObject obj, CldBasic CldBasic) {
		obj.setVal(VC.DAYS_REDUCED_CAPTURE, CldBasic.days_reduced_capture);
		obj.setVal(VC.TIME_UNITS_FUTURE, CldBasic.time_units_future);
		obj.setVal(VC.FUTURE_REDUCT_AVG, CldBasic.future_reduct_avg);
		return obj;
	}

	static DbDataObject setCLDItems(DbDataObject obj, CldBasic CldBasic) {
		obj.setVal(VC.REPAIR_COST, CldBasic.repair_cost);
		return obj;
	}

	public static CldBasic setValue(CldBasic CldBasic, String field, Object value) {
		switch (field) {
		case VC.ASSET_TYPE_ID:
			CldBasic.asset_type_id = Integer.parseInt(value.toString());
			break;
		case VC.SUBSECTOR:
			CldBasic.subsector = value.toString();
			break;
		case VC.YIELD_REDUCTION:
			CldBasic.yield_reduction = Float.parseFloat(value.toString());
			break;
		case VC.RECOVERY_COST:
			CldBasic.recovery_cost = Float.parseFloat(value.toString());
			break;
		case VC.RETURN_REVENUE:
			CldBasic.return_revenue = Float.parseFloat(value.toString());
			break;
		case VC.IS_REPLANT_POSSIBLE:
			CldBasic.is_replant_possible = Boolean.parseBoolean(value.toString());
			break;
		case VC.YRS_UNTIL_RECOVER:
			CldBasic.yrs_until_recover = Float.parseFloat(value.toString());
			break;
		case VC.YRS_UNTIL_PRODUCTIVE:
			CldBasic.yrs_until_productive = Float.parseFloat(value.toString());
			break;
		case VC.AVG_WEIGHT_DEAD:
			CldBasic.avg_weight_dead = Float.parseFloat(value.toString());
			break;
		case VC.DAYS_REDUCED_CAPTURE:
			CldBasic.days_reduced_capture = Float.parseFloat(value.toString());
			break;
		case VC.TIME_UNITS_FUTURE:
			CldBasic.time_units_future = Float.parseFloat(value.toString());
			break;
		case VC.FUTURE_REDUCT_AVG:
			CldBasic.future_reduct_avg = Float.parseFloat(value.toString());
			break;
		case VC.ASSET_CLAIM_ID:
			CldBasic.current_asset_claim_id = Integer.parseInt(value.toString());
			break;
		case VC.CLD_ID:
			CldBasic.cld_id = value.toString();
			break;
		case VC.C_DAMAGED_UNITS:
			CldBasic.c_damaged_units = Float.parseFloat(value.toString());
			break;
		case VC.C_DESTROYED_UNITS:
			CldBasic.c_destroyed_units = Float.parseFloat(value.toString());
			break;
		case VC.BROODSTOCK_UNITS_LOST:
			CldBasic.broodstock_units_lost = Float.parseFloat(value.toString());
			break;
		case VC.REPAIR_COST:
			CldBasic.repair_cost = Float.parseFloat(value.toString());
			break;
		case VC.REPLACEMENT_COST:
			CldBasic.replacement_cost = Float.parseFloat(value.toString());
			break;
		case VC.STD_INCOME_PER_UNIT:
			CldBasic.std_annual_income = Float.parseFloat(value.toString());
			break;
		case VC.REPLANTED_INCOME:
			CldBasic.replanted_income = Float.parseFloat(value.toString());
			break;
		case VC.AFFECTED_AREA:
			CldBasic.affected_area = Float.parseFloat(value.toString());
			break;
		case VC.DECREASE_SHARE:
			CldBasic.decrease_share = Float.parseFloat(value.toString());
			break;
		case VC.REPLANTING_INDEX:
			CldBasic.replanting_index = Float.parseFloat(value.toString());
			break;
		case VC.REPLANTING_INDEX_COST:
			CldBasic.replanting_index_cost = Float.parseFloat(value.toString());
			break;
		case VC.HARVEST_VALUE:
			CldBasic.harvest_value = Float.parseFloat(value.toString());
			break;
		case VC.YEARS_OF_REDUCTION:
			CldBasic.years_of_reduction = Float.parseFloat(value.toString());
			break;
		default:
			break;
		}
		return CldBasic;
	}

	static Object getValue(CldBasic CldBasic, String field) {
		Object o = null;
		switch (field) {
		case VC.ASSET_TYPE_ID:
			o = CldBasic.asset_type_id;
			break;
		case VC.SUBSECTOR:
			o = CldBasic.subsector;
			break;
		case VC.YIELD_REDUCTION:
			o = CldBasic.yield_reduction;
			break;
		case VC.RECOVERY_COST:
			o = CldBasic.recovery_cost;
			break;
		case VC.RETURN_REVENUE:
			o = CldBasic.return_revenue;
			break;
		case VC.IS_REPLANT_POSSIBLE:
			o = CldBasic.is_replant_possible;
			break;
		case VC.YRS_UNTIL_RECOVER:
			o = CldBasic.yrs_until_recover;
			break;
		case VC.YRS_UNTIL_PRODUCTIVE:
			o = CldBasic.yrs_until_productive;
			break;
		case VC.AVG_WEIGHT_DEAD:
			o = CldBasic.avg_weight_dead;
			break;
		case VC.DAYS_REDUCED_CAPTURE:
			o = CldBasic.days_reduced_capture;
			break;
		case VC.TIME_UNITS_FUTURE:
			o = CldBasic.time_units_future;
			break;
		case VC.FUTURE_REDUCT_AVG:
			o = CldBasic.future_reduct_avg;
			break;
		case VC.REPAIR_COST:
			o = CldBasic.repair_cost;
			break;
		case VC.BROODSTOCK_UNITS_LOST:
			o = CldBasic.broodstock_units_lost;
			break;
		case VC.REPLACEMENT_COST:
			o = CldBasic.replacement_cost;
			break;
		case VC.STD_ANNUAL_INCOME:
			o = CldBasic.std_annual_income;
			break;
		case VC.REPLANTED_INCOME:
			o = CldBasic.replanted_income;
			break;
		case VC.AFFECTED_AREA:
			o = CldBasic.affected_area;
			break;
		case VC.DECREASE_SHARE:
			o = CldBasic.decrease_share;
			break;
		case VC.REPLANTING_INDEX:
			o = CldBasic.replanting_index;
			break;
		case VC.REPLANTING_INDEX_COST:
			o = CldBasic.replanting_index_cost;
			break;
		case VC.HARVEST_VALUE:
			o = CldBasic.harvest_value;
			break;
		case VC.YEARS_OF_REDUCTION:
			o = CldBasic.years_of_reduction;
			break;
		default:
			break;
		}
		return o;
	}

	public List<String> saveObject(long objectId, CldBasic cld, boolean isExistingObject, DbReader dbr, SvReader svr,
			SvWriter svw) throws SvException {
		List<String> errorsList = new ArrayList<>();
		DbDataObject dbo = null;
		errorsList = checkValidCLDBasicData(cld, true, svr);
		if (errorsList.isEmpty()) {
			String cld_id = VC.EMPTY_STRING;
			DbWriter dbw = new DbWriter();
			DbDataObject assetType = null;
			if (objectId == 0) {
				dbo = new DbDataObject();
				dbo.setObjectType(SvReader.getTypeIdByName(VC.CLD_BASIC));
				cld_id = dbw.generateUniqueId(VC.CLD_BASIC, svr);
				dbo.setVal(VC.CLD_ID, cld_id);
				assetType = svr.getObjectById(cld.asset_type_id, SvReader.getTypeIdByName(VC.ASSET_TYPE), null);
				if (assetType != null) {
					cld.subsector = assetType.getVal(VC.SUBSECTOR).toString();
				}
			} else {
				dbo = DbReader.getObjectVersion(objectId, VC.CLD_BASIC, true, svr);
				cld_id = dbo.getVal(VC.CLD_ID).toString();
				assetType = svr.getObjectById(cld.asset_type_id, SvReader.getTypeIdByName(VC.ASSET_TYPE), null);
			}
			dbo = setCLDValues(dbo, cld);
			svw.saveObject(dbo);

			DbDataArray savedObjects = new DbReader().searchForObjects(SvReader.getTypeIdByName(VC.CLD_BASIC),
					VC.CLD_ID, cld_id, svr);
			if (!savedObjects.isEmpty()) {
				dbo = savedObjects.get(0);
				DbDataObject assetClaim = svr.getObjectById(cld.current_asset_claim_id,
						SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);
				if (assetClaim != null) {
					assetClaim.setVal(VC.CLD_OBJECT_ID, dbo.getObjectId());

					/*
					 * if (!Objects.isNull(cld.c_damaged_units)) { if
					 * (!Objects.isNull(assetClaim.getVal(VC.C_DAMAGED_UNITS))) { if
					 * (Float.parseFloat( assetClaim.getVal(VC.C_DAMAGED_UNITS).toString()) !=
					 * cld.c_damaged_units) { assetClaim.setVal(VC.C_DAMAGED_UNITS,
					 * cld.c_damaged_units); } } else { assetClaim.setVal(VC.C_DAMAGED_UNITS,
					 * cld.c_damaged_units); } } if (!Objects.isNull(cld.c_destroyed_units)) { if
					 * (!Objects.isNull(assetClaim.getVal(VC.C_DESTROYED_UNITS))) { if
					 * (Float.parseFloat( assetClaim.getVal(VC.C_DESTROYED_UNITS).toString()) !=
					 * cld.c_destroyed_units) { assetClaim.setVal(VC.C_DESTROYED_UNITS,
					 * cld.c_destroyed_units); } } else { assetClaim.setVal(VC.C_DESTROYED_UNITS,
					 * cld.c_destroyed_units); } }
					 */
					svw.saveObject(assetClaim);
				}
				String secondTableName = dbr.findAdditionalTableName(assetType.getVal(VC.CATEGORY).toString(), svr);
				DbDataObject childTable = null;
				if (!secondTableName.equals(VC.EMPTY_STRING)) {
					DbDataArray childTables = svr.getObjectsByParentId(dbo.getObjectId(),
							SvReader.getTypeIdByName(secondTableName), null);
					if (!childTables.isEmpty()) {
						childTable = childTables.get(0);
					} else {
						childTable = new DbDataObject();
						childTable.setObjectType(SvReader.getTypeIdByName(secondTableName));
						childTable.setParentId(dbo.getObjectId());
					}
					switch (secondTableName) {
					case VC.CLD_CROPS_ANNUAL:
						setCLDCropsAnnual(childTable, cld);
						break;
					case VC.CLD_CROPS_PERENNIAL:
						setCLDCropsPerennial(childTable, cld);
						break;
					case VC.CLD_LIVESTOCK:
						setCLDLivestock(childTable, cld);
						break;
					case VC.CLD_FISHERY:
						setCLDFishery(childTable, cld);
						break;
					case VC.CLD_FORESTRY:
						setCLDForestry(childTable, cld);
						break;
					case VC.CLD_AQUACULTURE:
						setCLDAquaculture(childTable, cld);
						break;
					case VC.CLD_ITEMS:
						setCLDItems(childTable, cld);
						break;
					default:
						break;
					}
					svw.saveObject(childTable);
				}
			}
		} else {
			log4j.trace("The following validation errors has appeared:");
			for (String error : errorsList)
				log4j.trace(error.toString());
		}
		return errorsList;
	}

	public List<String> checkValidCLDBasicData(CldBasic cld, Boolean checkNotNullConstraints, SvReader svr) {
		List<String> errors = new ArrayList<String>(0);
		if (checkNotNullConstraints) {
			ArrayList<String> mandatoryFields = new ArrayList<String>();
			mandatoryFields.add(VC.ASSET_TYPE_ID);
			for (String tempMandatoryField : mandatoryFields) {
				if (CldBasic.getValue(cld, tempMandatoryField) == null) {
					errors.add("The field: " + tempMandatoryField + " is mandatory.");
				}
			}
		}
		return errors;
	}

}
