package objects.calculation;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.prtech.pdna.DbReader;
import com.prtech.pdna.VC;
import com.prtech.svarog.SvException;
import com.prtech.svarog.SvReader;
import com.prtech.svarog.SvWriter;
import com.prtech.svarog_common.DbDataArray;
import com.prtech.svarog_common.DbDataObject;

public class ClaimCalculation {

	static final Logger log4j = LogManager.getLogger(ClaimCalculation.class.getName());
	public String type;
	public long converter_id;
	public float damage;
	public float loss;
	public float total_cost;
	public String currency;
	public String note;

	public ClaimCalculation() {
	}

	static DbDataObject setValues(DbDataObject obj, ClaimCalculation calc) {
		obj.setVal(VC.CONVERTER_ID, calc.converter_id);
		obj.setVal(VC.TYPE, calc.type);
		obj.setVal(VC.DAMAGE, calc.damage);
		obj.setVal(VC.LOSS, calc.loss);
		obj.setVal(VC.TOTAL_COST, calc.total_cost);
		obj.setVal(VC.CURRENCY, calc.currency);
		obj.setVal(VC.NOTE, calc.note);
		return obj;
	}

	public static DbDataObject setDefaultValuesInTypeAsset(DbDataObject assetClaim) throws SvException {
		DbDataObject calculation = new DbDataObject();
		calculation.setObjectType(SvReader.getTypeIdByName(VC.CLAIM_CALCULATION));
		calculation.setVal(VC.CURRENCY, VC.codeValue_3);
		calculation.setVal(VC.TYPE, VC.ASSET);
		calculation.setParentId(assetClaim.getObjectId());
		return calculation;
	}

	public static DbDataObject setDefaultValuesInTypeDisaster(long disaster_claim_id) throws SvException {
		DbDataObject calculation = new DbDataObject();
		calculation.setObjectType(SvReader.getTypeIdByName(VC.CLAIM_CALCULATION));
		calculation.setVal(VC.CURRENCY, VC.codeValue_3);
		calculation.setVal(VC.TYPE, VC.DISASTER);
		calculation.setParentId(disaster_claim_id);
		return calculation;
	}

	static ClaimCalculation setValue(ClaimCalculation calc, String field, Object value) {
		switch (field) {
		case VC.TYPE:
			calc.type = value.toString();
			break;
		case VC.CONVERTER_ID:
			calc.converter_id = Integer.parseInt(value.toString());
			break;
		case VC.DAMAGE:
			calc.damage = Float.parseFloat(value.toString());
			break;
		case VC.LOSS:
			calc.loss = Float.parseFloat(value.toString());
			break;
		case VC.TOTAL_COST:
			calc.total_cost = Float.parseFloat(value.toString());
			break;
		case VC.CURRENCY:
			calc.currency = value.toString();
			break;
		case VC.NOTE:
			calc.note = value.toString();
			break;
		default:
			break;
		}
		return calc;
	}

	static Object getValue(ClaimCalculation calc, String field) {
		Object o = null;
		switch (field) {
		case VC.CONVERTER_ID:
			o = calc.converter_id;
			break;
		case VC.TYPE:
			o = calc.type;
			break;
		case VC.DAMAGE:
			o = calc.damage;
			break;
		case VC.LOSS:
			o = calc.loss;
			break;
		case VC.TOTAL_COST:
			o = calc.total_cost;
			break;
		case VC.CURRENCY:
			o = calc.currency;
			break;
		case VC.NOTE:
			o = calc.note;
			break;
		default:
			break;
		}
		return o;
	}

	protected void saveObject(long objectId, ClaimCalculation calc, SvReader svr, SvWriter svw) throws SvException {
		List<String> errorsList = checkValidData(objectId, calc, true, svr);
		if (errorsList.isEmpty()) {
			DbDataObject dbo = null;
			if (objectId == 0) {
				dbo = new DbDataObject();
				dbo.setObjectType(SvReader.getTypeIdByName(VC.CLAIM_CALCULATION));
			} else {
				dbo = DbReader.getObjectVersion(objectId, VC.CLAIM_CALCULATION, true, svr);
			}
			dbo = setValues(dbo, calc);
			svw.saveObject(dbo);
		} else {
			log4j.trace("The following validation errors has appeared:");
			for (String error : errorsList)
				log4j.trace(error.toString());
		}
	}

	public List<String> checkValidData(long objectId, ClaimCalculation calc, Boolean checkNotNullConstraints,
			SvReader svr) {
		List<String> errors = new ArrayList<String>(0);

		if (checkNotNullConstraints) {
			ArrayList<String> mandatoryFields = new ArrayList<String>();
			mandatoryFields.add(VC.CURRENCY);
			mandatoryFields.add(VC.TYPE);

			for (String tempMandatoryField : mandatoryFields) {
				if (ClaimCalculation.getValue(calc, tempMandatoryField) == null)
					errors.add("The field: " + tempMandatoryField + " is mandatory.");
			}
		}
		return errors;
	}

	public void assetClaimDataCalculate(DbDataObject assetClaim, DbDataObject calc, boolean isNewCalculation,
			DbReader dbr, SvReader svr, SvWriter svw) throws Exception {
		DbDataObject asset_type = null;
		DbDataObject cld_basic = null;
		DbDataObject additional_cld = null;
		if (assetClaim != null) {
			asset_type = svr.getObjectById((Long) assetClaim.getVal(VC.ASSET_TYPE_ID),
					SvReader.getTypeIdByName(VC.ASSET_TYPE), null);
			cld_basic = svr.getObjectById((Long) assetClaim.getVal(VC.CLD_OBJECT_ID),
					SvReader.getTypeIdByName(VC.CLD_BASIC), null);
			if (cld_basic != null) {
				String additionalTableName = dbr.findAdditionalTableName(asset_type.getVal(VC.CATEGORY).toString(),
						svr);
				if (additionalTableName != VC.EMPTY_STRING) {
					DbDataArray additional_clds = svr.getObjectsByParentId(cld_basic.getObjectId(),
							SvReader.getTypeIdByName(additionalTableName), null);
					if (!additional_clds.getItems().isEmpty()) {
						additional_cld = additional_clds.get(0);
					}
				}
			}
			DbDataObject newCalculations = null;
			String subsector = asset_type.getVal(VC.SUBSECTOR).toString();
			switch (subsector) {
			case VC.codeValue_1:
				newCalculations = calculateCropSubsector(assetClaim, asset_type, cld_basic, additional_cld, svr);
				break;
			case VC.codeValue_2:
				newCalculations = calculateLivestockSubsector(assetClaim, asset_type, cld_basic, svr);
				break;
			case VC.codeValue_3:
				newCalculations = calculateAquacultureSubsector(assetClaim, asset_type, cld_basic, additional_cld, svr);
				break;
			case VC.codeValue_5:
				newCalculations = calculateForestrySubsector(assetClaim, asset_type, cld_basic, additional_cld, svr);
				break;
			case VC.codeValue_6:
				newCalculations = calculateItemsSubsector(assetClaim, asset_type, cld_basic, additional_cld, svr);
				break;
			}
			boolean haveChangesInCalculation = false;
			if (!isNewCalculation) {
				if (!asset_type.getVal(VC.SUBSECTOR).equals(VC.codeValue_3)) {
					if (Float.parseFloat(calc.getVal(VC.DAMAGE).toString()) != Float
							.parseFloat(newCalculations.getVal(VC.DAMAGE).toString()))
						haveChangesInCalculation = true;
				}
				if (Float.parseFloat(calc.getVal(VC.LOSS).toString()) != Float
						.parseFloat(newCalculations.getVal(VC.LOSS).toString()))
					haveChangesInCalculation = true;
				else if (Float.parseFloat(calc.getVal(VC.TOTAL_COST).toString()) != Float
						.parseFloat(newCalculations.getVal(VC.TOTAL_COST).toString()))
					haveChangesInCalculation = true;
			}
			if (isNewCalculation || haveChangesInCalculation) {
				calc.setVal(VC.DAMAGE, newCalculations.getVal(VC.DAMAGE));
				calc.setVal(VC.LOSS, newCalculations.getVal(VC.LOSS));
				calc.setVal(VC.TOTAL_COST, newCalculations.getVal(VC.TOTAL_COST));
				svw.saveObject(calc);
			}
		}
	}

	private DbDataObject calculateCropSubsector(DbDataObject assetClaim, DbDataObject assetType, DbDataObject cld_basic,
			DbDataObject additional_cld, SvReader svr) throws Exception {
		// garantirame deka assetclaim i assettype ne se null
		SvCalculatorExpression svce = new SvCalculatorExpression();
		DbDataObject calculationObject = new DbDataObject();
		calculationObject.setObjectType(SvReader.getTypeIdByName(VC.CLAIM_CALCULATION));
		Object A;
		Object B;
		Object C;
		Object d;
		Object e;
		Object F;
		Object D;
		Object L1;
		Object L2;
		Object L3;
		Object LOSS = new BigDecimal(0);
		Object DAMAGE = new BigDecimal(0);
		boolean calculateByItem = false;
		if (!Objects.isNull(cld_basic) && !Objects.isNull(additional_cld)
				&& assetType.getVal(VC.CATEGORY).equals(VC.codeValue_11)) {
			A = svce.multiplyTwoValues(assetClaim.getVal(VC.C_DESTROYED_UNITS), cld_basic.getVal(VC.STD_ANNUAL_INCOME));
			LOSS = A;
			Object convertPercent = svce.divideTwoValues(cld_basic.getVal(VC.YIELD_REDUCTION), new BigDecimal("100"));
			B = svce.multiplyThreeValues(convertPercent, assetClaim.getVal(VC.C_DAMAGED_UNITS),
					cld_basic.getVal(VC.STD_ANNUAL_INCOME));
			LOSS = svce.sumTwoValues(LOSS, B);
			C = svce.multiplyTwoValues(assetClaim.getVal(VC.C_DAMAGED_UNITS), cld_basic.getVal(VC.RECOVERY_COST));
			LOSS = svce.sumTwoValues(LOSS, C);
			if (!Objects.isNull(additional_cld) && (boolean) additional_cld.getVal(VC.IS_REPLANT_POSSIBLE)) {
				d = svce.multiplyTwoValues(assetClaim.getVal(VC.C_DESTROYED_UNITS),
						cld_basic.getVal(VC.REPLACEMENT_COST));
				e = svce.multiplyTwoValues(assetClaim.getVal(VC.C_DESTROYED_UNITS),
						cld_basic.getVal(VC.RETURN_REVENUE));
				F = svce.substractTwoValues(d, e);
				LOSS = svce.sumTwoValues(LOSS, F);
			}
		} else if (!Objects.isNull(cld_basic) && !Objects.isNull(additional_cld)
				&& assetType.getVal(VC.CATEGORY).equals(VC.codeValue_12)) {
			// perennial
			D = svce.multiplyTwoValuesAndSubstractOneValue(assetClaim.getVal(VC.C_DESTROYED_UNITS),
					cld_basic.getVal(VC.REPLACEMENT_COST), cld_basic.getVal(VC.RETURN_REVENUE));
			DAMAGE = D;
			Object convertPercent = svce.divideTwoValues(cld_basic.getVal(VC.YIELD_REDUCTION), new BigDecimal("100"));
			L1 = svce.multiplyFourValues(assetClaim.getVal(VC.C_DAMAGED_UNITS),
					additional_cld.getVal(VC.YRS_UNTIL_RECOVER), convertPercent,
					cld_basic.getVal(VC.STD_ANNUAL_INCOME));
			LOSS = L1;
			L2 = svce.multiplyThreeValues(assetClaim.getVal(VC.C_DESTROYED_UNITS),
					additional_cld.getVal(VC.YRS_UNTIL_PRODUCTIVE), cld_basic.getVal(VC.STD_ANNUAL_INCOME));
			LOSS = svce.sumTwoValues(LOSS, L2);
			L3 = svce.multiplyThreeValues(assetClaim.getVal(VC.C_DAMAGED_UNITS),
					additional_cld.getVal(VC.YRS_UNTIL_RECOVER), cld_basic.getVal(VC.RECOVERY_COST));
			LOSS = svce.sumTwoValues(LOSS, L3);
		} else {
			calculateByItem = true;
			calculationObject = calculateItemsSubsector(assetClaim, assetType, cld_basic, additional_cld, svr);
		}
		if (!calculateByItem) {
			calculationObject.setVal(VC.DAMAGE, DAMAGE);
			calculationObject.setVal(VC.LOSS, LOSS);
			calculationObject.setVal(VC.TOTAL_COST, svce.sumTwoValues(DAMAGE, LOSS));
		}
		return calculationObject;
	}

	/**
	 * Calculate damage and loss for Livestock
	 * 
	 * @param assetClaim
	 * @param assetType
	 * @param cld_basic
	 * @param svr
	 * @return
	 * @throws Exception
	 */
	private DbDataObject calculateLivestockSubsector(DbDataObject assetClaim, DbDataObject assetType,
			DbDataObject cld_basic, SvReader svr) throws Exception {
		SvCalculatorExpression svce = new SvCalculatorExpression();
		DbDataObject calculationObject = new DbDataObject();
		calculationObject.setObjectType(SvReader.getTypeIdByName(VC.CLAIM_CALCULATION));
		Object L1;
		Object L2;
		Object L3;
		Object LOSS = new BigDecimal(0);
		Object DAMAGE = new BigDecimal(0);
		if (assetType.getVal(VC.CATEGORY).equals(VC.codeValue_21) && !Objects.isNull(cld_basic)) {
			Object damagedUnits = assetClaim.getVal(VC.DAMAGED_UNITS);
			Object destroyedUnits = assetClaim.getVal(VC.DESTROYED_UNITS);
			Object stdAnnualIncome = cld_basic.getVal(VC.STD_ANNUAL_INCOME);
			// calculate damage
			DAMAGE = svce.multiplyTwoValuesAndSubstractOneValue(destroyedUnits, cld_basic.getVal(VC.REPLACEMENT_COST),
					cld_basic.getVal(VC.RETURN_REVENUE));
			// calculate loss
			Object convertPercent = svce.divideTwoValues(cld_basic.getVal(VC.YIELD_REDUCTION), new BigDecimal("100"));
			L1 = svce.multiplyThreeValues(damagedUnits, convertPercent, stdAnnualIncome);
			L2 = svce.multiplyTwoValues(destroyedUnits, stdAnnualIncome);
			L3 = svce.multiplyTwoValues(damagedUnits, cld_basic.getVal(VC.RECOVERY_COST));
			LOSS = svce.sumThreeValues(L1, L2, L3);
			calculationObject.setVal(VC.DAMAGE, DAMAGE);
			calculationObject.setVal(VC.LOSS, LOSS);
			calculationObject.setVal(VC.TOTAL_COST, svce.sumTwoValues(DAMAGE, LOSS));
		} else {
			calculationObject = calculateItemsSubsector(assetClaim, assetType, cld_basic, null, svr);
		}
		return calculationObject;
	}

	/**
	 * Calculate damage and loss for aquaculture
	 * 
	 * @param assetClaim
	 * @param assetType
	 * @param cld_basic
	 * @param additional_cld
	 * @param svr
	 * @return
	 * @throws Exception
	 */
	private DbDataObject calculateAquacultureSubsector(DbDataObject assetClaim, DbDataObject assetType,
			DbDataObject cld_basic, DbDataObject additional_cld, SvReader svr) throws Exception {
		SvCalculatorExpression svce = new SvCalculatorExpression();
		DbDataObject calculationObject = new DbDataObject();
		calculationObject.setObjectType(SvReader.getTypeIdByName(VC.CLAIM_CALCULATION));
		Object L1;
		Object L2;
		Object LOSS = new BigDecimal(0);
		Object DAMAGE = new BigDecimal(0);
		Object TOTAL_COST = new BigDecimal(0);
		String assetTypeCategory = assetType.getVal(VC.CATEGORY).toString();
		String assetTypeType = assetType.getVal(VC.TYPE).toString();
		if (assetTypeCategory.equals(VC.codeValue_31)) {
			if (cld_basic != null) {
				Object destroyedUnits = assetClaim.getVal(VC.DESTROYED_UNITS);
				Object damagedUnits = assetClaim.getVal(VC.DAMAGED_UNITS);
				Object stdAnnualIncome = cld_basic.getVal(VC.STD_ANNUAL_INCOME);
				switch (assetTypeType) {
				case VC.codeValue_313:
				case VC.codeValue_314:
					DAMAGE = svce.multiplyTwoValues(destroyedUnits, cld_basic.getVal(VC.REPLACEMENT_COST));
					TOTAL_COST = DAMAGE;
					break;
				case VC.codeValue_311:
				case VC.codeValue_312:
					Object reductionYieldPercent = svce.divideTwoValues(cld_basic.getVal(VC.YIELD_REDUCTION),
							new BigDecimal("100"));
					L1 = svce.multiplyThreeValues(damagedUnits, reductionYieldPercent, stdAnnualIncome);
					L2 = svce.multiplyTwoValues(damagedUnits, cld_basic.getVal(VC.RECOVERY_COST));
					LOSS = svce.sumTwoValues(L1, L2);
					TOTAL_COST = LOSS;
					break;
				}
			}
			calculationObject.setVal(VC.DAMAGE, DAMAGE);
			calculationObject.setVal(VC.LOSS, LOSS);
			calculationObject.setVal(VC.TOTAL_COST, TOTAL_COST);
		} else {
			calculationObject = calculateItemsSubsector(assetClaim, assetType, cld_basic, additional_cld, svr);
		}
		return calculationObject;
	}

	/**
	 * Calculate damage and loss for FORESTRY subsector
	 * 
	 * @param assetClaim
	 * @param assetType
	 * @param cld_basic
	 * @param additional_cld
	 * @param svr
	 * @return
	 * @throws Exception
	 */
	private DbDataObject calculateForestrySubsector(DbDataObject assetClaim, DbDataObject assetType,
			DbDataObject cld_basic, DbDataObject additional_cld, SvReader svr) throws Exception {
		SvCalculatorExpression svce = new SvCalculatorExpression();
		DbDataObject calculationObject = new DbDataObject();
		calculationObject.setObjectType(SvReader.getTypeIdByName(VC.CLAIM_CALCULATION));
		Object LOSS = new BigDecimal(0);
		Object DAMAGE = new BigDecimal(0);
		if (assetType.getVal(VC.CATEGORY).equals(VC.codeValue_51)) {
			if (!Objects.isNull(cld_basic) && !Objects.isNull(additional_cld)) {
				Object decreaseSharePercent = svce.divideTwoValues(additional_cld.getVal(VC.DECREASE_SHARE),
						new BigDecimal("100"));
				Object damagedUnits = assetClaim.getVal(VC.DAMAGED_UNITS);
				Object firstMultipiler = svce.multiplyFourValues(damagedUnits, decreaseSharePercent,
						additional_cld.getVal(VC.HARVEST_VALUE), additional_cld.getVal(VC.YEARS_OF_REDUCTION));
				Object secondMultipiler = svce.multiplyFourValues(damagedUnits, decreaseSharePercent,
						additional_cld.getVal(VC.REPLANTING_INDEX), additional_cld.getVal(VC.REPLANTING_INDEX_COST));
				LOSS = svce.sumTwoValues(firstMultipiler, secondMultipiler);
			}
			calculationObject.setVal(VC.DAMAGE, DAMAGE);
			calculationObject.setVal(VC.LOSS, LOSS);
			calculationObject.setVal(VC.TOTAL_COST, svce.sumTwoValues(DAMAGE, LOSS));
		} else {
			calculationObject = calculateItemsSubsector(assetClaim, assetType, cld_basic, additional_cld, svr);
		}
		return calculationObject;
	}

	/**
	 * Method that calculates damage and loss for items
	 * 
	 * @param assetClaim
	 * @param assetType
	 * @param cld_basic
	 * @param additional_cld
	 * @param svr
	 * @return
	 * @throws Exception
	 */
	private DbDataObject calculateItemsSubsector(DbDataObject assetClaim, DbDataObject assetType,
			DbDataObject cld_basic, DbDataObject additional_cld, SvReader svr) throws Exception {
		SvCalculatorExpression svce = new SvCalculatorExpression();
		DbDataObject calculationObject = new DbDataObject();
		calculationObject.setObjectType(SvReader.getTypeIdByName(VC.CLAIM_CALCULATION));
		Object A;
		Object B;
		Object LOSS = new BigDecimal(0);
		Object DAMAGE = new BigDecimal(0);
		if (cld_basic != null) {
			switch (assetType.getVal(VC.SUBSECTOR).toString()) {
			case VC.codeValue_3:
				A = svce.multiplyTwoValues(assetClaim.getVal(VC.DESTROYED_UNITS),
						cld_basic.getVal(VC.REPLACEMENT_COST));
				DAMAGE = A;
				break;
			case VC.codeValue_5:
				LOSS = svce.multiplyTwoValues(cld_basic.getVal(VC.REPLACEMENT_COST),
						assetClaim.getVal(VC.DAMAGED_UNITS));
				break;
			case VC.codeValue_6:
				A = svce.multiplyTwoValues(assetClaim.getVal(VC.DESTROYED_UNITS),
						cld_basic.getVal(VC.REPLACEMENT_COST));
				DAMAGE = A;
				if (assetType.getVal(VC.SUBSECTOR).equals(VC.codeValue_6) && additional_cld != null) {
					B = svce.multiplyTwoValues(assetClaim.getVal(VC.DAMAGED_UNITS),
							additional_cld.getVal(VC.REPAIR_COST));
					DAMAGE = svce.sumTwoValues(DAMAGE, B);
				}
				break;
			default:
				A = svce.multiplyTwoValues(assetClaim.getVal(VC.DESTROYED_UNITS),
						cld_basic.getVal(VC.REPLACEMENT_COST));
				DAMAGE = A;
				break;
			}
		}
		calculationObject.setVal(VC.DAMAGE, DAMAGE);
		calculationObject.setVal(VC.LOSS, LOSS);
		calculationObject.setVal(VC.TOTAL_COST, svce.sumTwoValues(DAMAGE, LOSS));
		return calculationObject;
	}

	public void calculateTotal(DbDataObject total, List<Long> ids, boolean isNewCalculation, SvReader svr,
			SvWriter svw) {
		SvCalculatorExpression svce = new SvCalculatorExpression();
		Object LOSS = new BigDecimal(0);
		Object DAMAGE = new BigDecimal(0);
		Object TOTAL = new BigDecimal(0);
		try {
			for (long id : ids) {
				DbDataObject dbo = svr.getObjectById(id, SvReader.getTypeIdByName(VC.CLAIM_CALCULATION), null);
				DAMAGE = svce.sumTwoValues(DAMAGE, dbo.getVal(VC.DAMAGE));
				LOSS = svce.sumTwoValues(LOSS, dbo.getVal(VC.LOSS));
				TOTAL = svce.sumTwoValues(TOTAL, dbo.getVal(VC.TOTAL_COST));
			}
			boolean haveChangesInCalculation = false;
			if (!isNewCalculation) {
				if (Float.parseFloat(total.getVal(VC.DAMAGE).toString()) != Float.parseFloat(DAMAGE.toString()))
					haveChangesInCalculation = true;
				else if (Float.parseFloat(total.getVal(VC.LOSS).toString()) != Float.parseFloat(LOSS.toString()))
					haveChangesInCalculation = true;
				else if (Float.parseFloat(total.getVal(VC.TOTAL_COST).toString()) != Float.parseFloat(TOTAL.toString()))
					haveChangesInCalculation = true;
			}
			if (isNewCalculation || haveChangesInCalculation) {
				total.setVal(VC.DAMAGE, DAMAGE);
				total.setVal(VC.LOSS, LOSS);
				total.setVal(VC.TOTAL_COST, TOTAL);
				svw.saveObject(total);
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
}