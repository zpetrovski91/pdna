package objects.calculation;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.prtech.pdna.DbReader;
import com.prtech.pdna.VC;
import com.prtech.svarog.SvException;
import com.prtech.svarog.SvReader;
import com.prtech.svarog_common.DbDataArray;
import com.prtech.svarog_common.DbDataObject;

public class DLCumulative {
	static final Logger log4j = LogManager.getLogger(DLCumulative.class.getName());
	public float crops_d;
	public float crops_l;
	public float crops_t;
	public float livestock_d;
	public float livestock_t;
	public float livestock_l;
	public float aquaculture_d;
	public float aquaculture_l;
	public float aquaculture_t;
	public float forestry_d;
	public float forestry_l;
	public float forestry_t;
	public float items_d;
	public float items_l;
	public float items_t;
	public float total_damage;
	public float total_loss;

	public DLCumulative() {
	}

	static DbDataObject setDlCummulativeValues(DbDataObject obj, DLCumulative dlCumulative) {
		obj.setVal(VC.CROPS_D, dlCumulative.crops_d);
		obj.setVal(VC.CROPS_L, dlCumulative.crops_l);
		obj.setVal(VC.CROPS_T, dlCumulative.crops_t);
		obj.setVal(VC.LIVESTOCK_D, dlCumulative.livestock_d);
		obj.setVal(VC.LIVESTOCK_L, dlCumulative.livestock_l);
		obj.setVal(VC.LIVESTOCK_T, dlCumulative.livestock_t);
		obj.setVal(VC.AQUACULTURE_D, dlCumulative.aquaculture_d);
		obj.setVal(VC.AQUACULTURE_L, dlCumulative.aquaculture_l);
		obj.setVal(VC.AQUACULTURE_T, dlCumulative.aquaculture_t);
		obj.setVal(VC.FORESTRY_D, dlCumulative.forestry_d);
		obj.setVal(VC.FORESTRY_L, dlCumulative.forestry_l);
		obj.setVal(VC.FORESTRY_T, dlCumulative.forestry_t);
		obj.setVal(VC.ITEMS_D, dlCumulative.items_d);
		obj.setVal(VC.ITEMS_L, dlCumulative.items_l);
		obj.setVal(VC.ITEMS_T, dlCumulative.items_t);
		obj.setVal(VC.TOTAL_DAMAGE, dlCumulative.total_damage);
		obj.setVal(VC.TOTAL_LOSS, dlCumulative.total_loss);
		return obj;
	}

	/**
	 * Set all inital values to zero
	 * 
	 * @param dlCUmulative
	 * @param fields
	 * @return
	 */
	static DbDataObject setAllValuesToZero(DbDataObject dlCUmulative, DbDataArray fields) {
		for (DbDataObject field : fields.getItems()) {
			dlCUmulative.setVal(field.getVal(VC.FIELD_NAME).toString(), new BigDecimal("0.00"));
		}
		return dlCUmulative;
	}

	/**
	 * Set all values from provided object to inital object
	 * 
	 * @param inital
	 * @param provided
	 * @param fields
	 */
	static void copyValues(DbDataObject inital, DbDataObject provided, DbDataArray fields) {
		String fieldName = VC.EMPTY_STRING;
		for (DbDataObject field : fields.getItems()) {
			fieldName = field.getVal(VC.FIELD_NAME).toString();
			inital.setVal(fieldName, provided.getVal(fieldName));
		}
	}

	public static DLCumulative setValue(DLCumulative dlCumulative, String field, Object value) {
		switch (field) {
		case VC.CROPS_D:
			dlCumulative.crops_d = Float.parseFloat(value.toString());
			break;
		case VC.CROPS_L:
			dlCumulative.crops_l = Float.parseFloat(value.toString());
			break;
		case VC.CROPS_T:
			dlCumulative.crops_t = Float.parseFloat(value.toString());
			break;
		case VC.LIVESTOCK_D:
			dlCumulative.livestock_d = Float.parseFloat(value.toString());
			break;
		case VC.LIVESTOCK_L:
			dlCumulative.livestock_l = Float.parseFloat(value.toString());
			break;
		case VC.LIVESTOCK_T:
			dlCumulative.livestock_t = Float.parseFloat(value.toString());
			break;
		case VC.AQUACULTURE_D:
			dlCumulative.aquaculture_d = Float.parseFloat(value.toString());
			break;
		case VC.AQUACULTURE_L:
			dlCumulative.aquaculture_l = Float.parseFloat(value.toString());
			break;
		case VC.AQUACULTURE_T:
			dlCumulative.aquaculture_t = Float.parseFloat(value.toString());
			break;
		case VC.FORESTRY_D:
			dlCumulative.forestry_d = Float.parseFloat(value.toString());
			break;
		case VC.FORESTRY_L:
			dlCumulative.forestry_l = Float.parseFloat(value.toString());
			break;
		case VC.FORESTRY_T:
			dlCumulative.forestry_t = Float.parseFloat(value.toString());
			break;
		case VC.ITEMS_D:
			dlCumulative.items_d = Float.parseFloat(value.toString());
			break;
		case VC.ITEMS_L:
			dlCumulative.items_l = Float.parseFloat(value.toString());
			break;
		case VC.ITEMS_T:
			dlCumulative.items_t = Float.parseFloat(value.toString());
			break;
		case VC.TOTAL_DAMAGE:
			dlCumulative.total_damage = Float.parseFloat(value.toString());
			break;
		case VC.TOTAL_LOSS:
			dlCumulative.total_loss = Float.parseFloat(value.toString());
			break;
		default:
			break;
		}
		return dlCumulative;
	}

	static Object getValue(DLCumulative dlCumulative, String field) {
		Object o = null;
		switch (field) {
		case VC.CROPS_D:
			o = dlCumulative.crops_d;
			break;
		case VC.CROPS_L:
			o = dlCumulative.crops_l;
			break;
		case VC.CROPS_T:
			o = dlCumulative.crops_t;
			break;
		case VC.LIVESTOCK_D:
			o = dlCumulative.livestock_d;
			break;
		case VC.LIVESTOCK_L:
			o = dlCumulative.livestock_l;
			break;
		case VC.LIVESTOCK_T:
			o = dlCumulative.livestock_t;
			break;
		case VC.FORESTRY_D:
			o = dlCumulative.forestry_d;
			break;
		case VC.FORESTRY_L:
			o = dlCumulative.forestry_l;
			break;
		case VC.FORESTRY_T:
			o = dlCumulative.forestry_t;
			break;
		case VC.ITEMS_D:
			o = dlCumulative.items_d;
			break;
		case VC.ITEMS_L:
			o = dlCumulative.items_l;
			break;
		case VC.ITEMS_T:
			o = dlCumulative.items_t;
			break;
		case VC.TOTAL_DAMAGE:
			o = dlCumulative.total_damage;
			break;
		case VC.TOTAL_LOSS:
			o = dlCumulative.total_loss;
			break;
		default:
			break;
		}
		return o;
	}

	/**
	 * Check if two objects are equal for the provided fieldNames
	 * 
	 * @param obj1
	 * @param obj2
	 * @param fields
	 * @return
	 */
	public Boolean checkIfObjectsAreEqual(DbDataObject obj1, DbDataObject obj2, DbDataArray fields) {
		String fieldName = VC.EMPTY_STRING;
		String value1 = VC.EMPTY_STRING;
		String value2 = VC.EMPTY_STRING;
		for (DbDataObject field : fields.getItems()) {
			fieldName = field.getVal(VC.FIELD_NAME).toString();
			if (obj1.getVal(fieldName) != null && obj2.getVal(fieldName) != null) {
				value1 = obj1.getVal(fieldName).toString();
				value2 = obj2.getVal(fieldName).toString();
				if (!value1.equals(value2))
					return false;
			}
		}
		return true;
	}

	/**
	 * Save DL_CUMULATIVE object data
	 * 
	 * @param objectId
	 * @param parentId
	 * @param calcMap
	 * @param calcToSave
	 * @param dbr
	 * @param svr
	 * @throws SvException
	 */
	public DbDataObject saveObject(Long objectId, Long parentId, Map<String, String> calcMap,
			BigDecimal totalDamageAllSubsectors, BigDecimal totalLossAllSubsectors, DbReader dbr, SvReader svr)
			throws SvException {
		DbDataObject dlCumulative = new DbDataObject();
		DbDataObject existingCumulative = new DbDataObject();
		DbDataArray fields = dbr.findFieldList(VC.DL_CUMULATIVE, VC.EMPTY_STRING, VC.EMPTY_STRING, svr);
		setAllValuesToZero(dlCumulative, fields);
		String subsector = VC.EMPTY_STRING;
		String subsectorName = VC.EMPTY_STRING;
		String val = VC.EMPTY_STRING;
		dlCumulative.setObjectType(SvReader.getTypeIdByName(VC.DL_CUMULATIVE));
		dlCumulative.setParentId(parentId);
		for (Entry<String, String> entry : calcMap.entrySet()) {
			subsector = entry.getKey();
			switch (subsector) {
			case VC.codeValue_1:
				subsectorName = "CROPS";
				break;
			case VC.codeValue_2:
				subsectorName = VC.LIVESTOCK;
				break;
			case VC.codeValue_3:
				subsectorName = VC.AQUACULTURE;
				break;
			case VC.codeValue_5:
				subsectorName = VC.FORESTRY;
				break;
			case VC.codeValue_6:
				subsectorName = VC.ITEMS;
				break;
			}
			val = entry.getValue();
			String[] parts = val.split("#");
			dlCumulative.setVal(subsectorName + "_D", new BigDecimal(parts[0].toString()));
			dlCumulative.setVal(subsectorName + "_L", new BigDecimal(parts[1].toString()));
			dlCumulative.setVal(subsectorName + "_T", new BigDecimal(parts[2].toString()));
		}
		dlCumulative.setVal(VC.TOTAL_DAMAGE, totalDamageAllSubsectors);
		dlCumulative.setVal(VC.TOTAL_LOSS, totalLossAllSubsectors);
		if (!objectId.equals(0L)) {
			existingCumulative = DbReader.getObjectVersion(objectId, VC.DL_CUMULATIVE, true, svr);
			if (!checkIfObjectsAreEqual(dlCumulative, existingCumulative, fields)) {
				copyValues(existingCumulative, dlCumulative, fields);
				return existingCumulative;
			}
		} else {
			return dlCumulative;
		}
		return null;
	}

	/**
	 * Calculate damage and loss per for aeach disaster by subsector and save in
	 * DL_CUMULATIVE table
	 * 
	 * @param dbr
	 * @param svr
	 * @return
	 * @throws Exception
	 */
	public DbDataObject calculateDamageAndLossPerSubsector(Long disasterClaimObjId, DbReader dbr, SvReader svr)
			throws Exception {
		DbDataArray assetClaims = null;
		DbDataArray claimCalculations = null;
		DbDataArray calcEntries = null;
		DbDataObject calcToSave = new DbDataObject();
		DbDataObject claimCalculation = null;
		DbDataObject assetType = null;
		DbDataObject caclEntry = null;
		BigDecimal damage = new BigDecimal(0);
		BigDecimal loss = new BigDecimal(0);
		BigDecimal totalCost = new BigDecimal(0);
		BigDecimal totalDamageAllSubsectors = new BigDecimal(0);
		BigDecimal totalLossAllSubsectors = new BigDecimal(0);
		String assetTypeSubsector = VC.EMPTY_STRING;
		String val = VC.EMPTY_STRING;
		String costs = VC.EMPTY_STRING;
		DbDataArray disasterClaims = null;
		Map<String, String> calculationsBySubsector = null;
		DbDataObject disasterClaim = svr.getObjectById(disasterClaimObjId, SvReader.getTypeIdByName(VC.DISASTER_CLAIM),
				null);
		DbDataObject disaster = svr.getObjectById(disasterClaim.getParentId(), SvReader.getTypeIdByName(VC.DISASTER),
				null);
		if (disaster != null) {
			calculationsBySubsector = new HashMap<String, String>();
			disasterClaims = svr.getObjectsByParentId(disaster.getObjectId(),
					SvReader.getTypeIdByName(VC.DISASTER_CLAIM), null);
			for (DbDataObject disasterClaimObj : disasterClaims.getItems()) {
				assetClaims = svr.getObjectsByParentId(disasterClaimObj.getObjectId(),
						SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);
				for (DbDataObject assetClaim : assetClaims.getItems()) {
					claimCalculations = svr.getObjectsByParentId(assetClaim.getObjectId(),
							SvReader.getTypeIdByName(VC.CLAIM_CALCULATION), null);
					if (claimCalculations != null && !claimCalculations.isEmpty()) {
						assetType = svr.getObjectById((Long) assetClaim.getVal(VC.ASSET_TYPE_ID),
								SvReader.getTypeIdByName(VC.ASSET_TYPE), null);
						assetTypeSubsector = assetType.getVal(VC.SUBSECTOR).toString();
						claimCalculation = claimCalculations.get(0);
						damage = new BigDecimal(claimCalculation.getVal(VC.DAMAGE).toString());
						totalDamageAllSubsectors = totalDamageAllSubsectors.add(damage);
						loss = new BigDecimal(claimCalculation.getVal(VC.LOSS).toString());
						totalLossAllSubsectors = totalLossAllSubsectors.add(loss);
						totalCost = new BigDecimal(claimCalculation.getVal(VC.TOTAL_COST).toString());
						if (calculationsBySubsector.containsKey(assetTypeSubsector)) {
							val = calculationsBySubsector.get(assetTypeSubsector);
							String[] parts = val.split("#");
							BigDecimal currentDamage = new BigDecimal(parts[0]);
							BigDecimal currentLoss = new BigDecimal(parts[1]);
							BigDecimal newDamage = currentDamage.add(damage);
							BigDecimal newLoss = currentLoss.add(loss);
							BigDecimal newTotalCost = newDamage.add(newLoss);
							costs = newDamage.toString() + "#" + newLoss.toString() + "#" + newTotalCost.toString();
							calculationsBySubsector.put(assetTypeSubsector, costs);
						} else {
							costs = damage.toString() + "#" + loss.toString() + "#" + totalCost.toString();
							calculationsBySubsector.put(assetTypeSubsector, costs);
						}
					}
				}
			}
		}
		calcEntries = svr.getObjectsByParentId(disaster.getObjectId(), SvReader.getTypeIdByName(VC.DL_CUMULATIVE),
				null);
		if (calcEntries != null && !calcEntries.isEmpty()) {
			caclEntry = calcEntries.get(0);
			calcToSave = saveObject(caclEntry.getObjectId(), disaster.getObjectId(), calculationsBySubsector,
					totalDamageAllSubsectors, totalLossAllSubsectors, dbr, svr);
		} else {
			calcToSave = saveObject(0L, disaster.getObjectId(), calculationsBySubsector, totalDamageAllSubsectors,
					totalLossAllSubsectors, dbr, svr);
		}
		return calcToSave;
	}
}