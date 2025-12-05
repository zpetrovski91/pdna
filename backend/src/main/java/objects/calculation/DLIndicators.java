package objects.calculation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import javax.ws.rs.core.MultivaluedMap;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.joda.time.DateTime;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.prtech.pdna.DbReader;
import com.prtech.pdna.DbWriter;
import com.prtech.pdna.HelperMethods;
import com.prtech.pdna.VC;
import com.prtech.svarog.I18n;
import com.prtech.svarog.SvException;
import com.prtech.svarog.SvReader;
import com.prtech.svarog.SvSequence;
import com.prtech.svarog.SvWriter;
import com.prtech.svarog_common.DbDataArray;
import com.prtech.svarog_common.DbDataObject;
import com.prtech.svarog_common.DbQueryObject;
import com.prtech.svarog_common.DbSearch.DbLogicOperand;
import com.prtech.svarog_common.ResponseHandler.MessageType;
import com.prtech.svarog_common.DbSearchCriterion;
import com.prtech.svarog_common.DbSearchExpression;
import com.prtech.svarog_common.ResponseHandler;

/**
 * Class for DLIndicators features
 *
 */
public class DLIndicators {

	static final Logger log4j = LogManager.getLogger(DLIndicators.class.getName());

	private DateTime calcDate;
	private Long calcNumber;
	private String subsector;
	private String category;
	private Long parentId;
	private List<String> indicatorCodes;
	private List<BigDecimal> indicatorValues;
	public SvReader svr;
	public SvWriter svw;
	public SvSequence svs;
	public DbReader dbr;
	public DbWriter dbw;

	public DLIndicators() {
		this.calcDate = new DateTime();
		this.calcNumber = 0L;
		this.category = VC.EMPTY_STRING;
		this.subsector = VC.EMPTY_STRING;
		this.parentId = 0L;
		this.indicatorCodes = new ArrayList<>();
		this.indicatorValues = new ArrayList<>();
	}

	public DLIndicators(String sessionId) throws SvException {
		this.calcDate = new DateTime();
		this.calcNumber = 0L;
		this.category = VC.EMPTY_STRING;
		this.subsector = VC.EMPTY_STRING;
		this.parentId = 0L;
		this.indicatorCodes = new ArrayList<>();
		this.indicatorValues = new ArrayList<>();
		this.svr = new SvReader(sessionId);
		this.svs = new SvSequence(sessionId);
		this.svw = new SvWriter(svr);
		this.dbr = new DbReader();
		this.dbw = new DbWriter();
	}

	public DLIndicators(DateTime calcDate, Long calcNumber, String subsector, String category, Long parentId,
			List<String> indicatorCodes, List<BigDecimal> indicatorValues) {
		super();
		this.calcNumber = calcNumber;
		this.calcDate = calcDate;
		this.subsector = subsector;
		this.category = category;
		this.parentId = parentId;
		this.indicatorCodes = indicatorCodes;
		this.indicatorValues = indicatorValues;
	}

	public DateTime getCalcDate() {
		return calcDate;
	}

	public void setCalcDate(DateTime calcDate) {
		this.calcDate = calcDate;
	}

	public Long getCalcNumber() {
		return calcNumber;
	}

	public void setCalcNumber(Long calcNumber) {
		this.calcNumber = calcNumber;
	}

	public String getSubsector() {
		return subsector;
	}

	public void setSubsector(String subsector) {
		this.subsector = subsector;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public List<String> getIndicatorCodes() {
		return indicatorCodes;
	}

	public void setIndicatorCodes(List<String> indicatorCodes) {
		this.indicatorCodes = indicatorCodes;
	}

	public List<BigDecimal> getIndicatorValues() {
		return indicatorValues;
	}

	public void setIndicatorValues(List<BigDecimal> indicatorValues) {
		this.indicatorValues = indicatorValues;
	}

	public Long getParentId() {
		return parentId;
	}

	public void setParentId(Long parentId) {
		this.parentId = parentId;
	}

	public SvReader getSvr() {
		return svr;
	}

	public void setSvr(SvReader svr) {
		this.svr = svr;
	}

	public SvWriter getSvw() {
		return svw;
	}

	public void setSvw(SvWriter svw) {
		this.svw = svw;
	}

	public DbReader getDbr() {
		return dbr;
	}

	public void setDbr(DbReader dbr) {
		this.dbr = dbr;
	}

	public DbWriter getDbw() {
		return dbw;
	}

	public void setDbw(DbWriter dbw) {
		this.dbw = dbw;
	}

	/**
	 * Method that checks division by zero and proper rounding
	 * 
	 * @param dividend
	 * @param divisor
	 * @return
	 */
	public BigDecimal checkConstraintsAndDivide(BigDecimal dividend, BigDecimal divisor) {
		BigDecimal quotient = new BigDecimal(0);
		if (BigDecimal.ZERO.compareTo(divisor) != 0) {
			quotient = dividend.divide(divisor, 2, RoundingMode.HALF_UP);
		}
		return quotient;
	}

	/**
	 * Method that calculates Damage and Loss indicators for subsectors
	 * Livestock,Crops and Aquaculture
	 * 
	 * @param assetClaims
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public List<DbDataObject> calculateIndicatorsForLivestockCropsAndAquaculture(List<DbDataObject> assetClaims,
			int countDisasterClaims, String subsectorName, DateTime calcDate, Long calcNumber, Long disasterId)
			throws SvException {
		HelperMethods help = new HelperMethods();
		List<BigDecimal> indicatorValues = new ArrayList<>();
		String category = VC.FULL;
		String subsector = VC.codeValue_2;
		int countAssetClaims = 0;
		int countYieldReductionCases = 0;
		int countConfirmedDestroyedUnitsCases = 0;
		int countConfirmedDamagedUnitsCases = 0;
		int countRecoveryCostCases = 0;
		int countBroodStockUnitsCases = 0;
		Double sumUnitsBefore = 0.00;
		int sumConfirmedDestroyedUnits = 0;
		int sumConfirmedDamagedUnits = 0;
		Double sumUnitsBeforeOfPositiveDestroyedUnits = 0.00;
		Double sumUnitsBeforeOfPositiveDamagedUnits = 0.00;
		Double sumDamage = 0.00;
		Double sumLoss = 0.00;
		Boolean annual = false;
		Boolean perrenial = false;
		Boolean aquaculture = false;
		int sumStdAnnualIncome = 0;
		int sumYieldReduction = 0;
		Double sumRecoveryCost = 0.00;
		int sumBroodstockUnits = 0;
		BigDecimal averageYieldReduction = new BigDecimal("0");
		switch (subsectorName) {
		case VC.AQUACULTURE:
			aquaculture = true;
			break;
		case VC.ANNUAL:
			annual = true;
			break;
		case VC.PERRENIAL:
			perrenial = true;
			break;
		default:
			break;
		}
		for (DbDataObject assetClaim : assetClaims) {
			Long assetClaimId = assetClaim.getObjectId();
			DbDataObject cld = null;
			String destroyedUntis = assetClaim.getVal(VC.DESTROYED_UNITS).toString();
			String damagedUnits = assetClaim.getVal(VC.DAMAGED_UNITS).toString();
			String unitsBefore = assetClaim.getVal(VC.UNITS_BEFORE).toString();
			Double unitsBeforeParsed = Double.parseDouble(unitsBefore);
			DbDataObject claimCalculation = null;
			++countAssetClaims;
			sumUnitsBefore += unitsBeforeParsed;
			if (!destroyedUntis.equals("0.00")) {
				sumConfirmedDestroyedUnits += Double.parseDouble(destroyedUntis);
				sumUnitsBeforeOfPositiveDestroyedUnits += unitsBeforeParsed;
				++countConfirmedDestroyedUnitsCases;
			}
			if (!damagedUnits.equals("0.00")) {
				sumConfirmedDamagedUnits += Double.parseDouble(damagedUnits);
				sumUnitsBeforeOfPositiveDamagedUnits += unitsBeforeParsed;
				++countConfirmedDamagedUnitsCases;
			}
			DbDataArray claimCalculations = svr.getObjectsByParentId(assetClaimId,
					SvReader.getTypeIdByName(VC.CLAIM_CALCULATION), null);
			if (claimCalculations != null && !claimCalculations.isEmpty()) {
				claimCalculation = claimCalculations.get(0);
			}
			if (claimCalculation != null) {
				sumDamage += Double.parseDouble(claimCalculation.getVal(VC.DAMAGE).toString());
				sumLoss += Double.parseDouble(claimCalculation.getVal(VC.LOSS).toString());
			}
			cld = svr.getObjectById((Long) assetClaim.getVal(VC.CLD_OBJECT_ID), SvReader.getTypeIdByName(VC.CLD_BASIC),
					null);
			if (cld != null) {
				if (aquaculture) {
					subsector = VC.codeValue_3;
					DbDataArray cldsAdditional = svr.getObjectsByParentId(cld.getObjectId(),
							SvReader.getTypeIdByName(VC.CLD_AQUACULTURE), null);
					if (cldsAdditional != null && !cldsAdditional.isEmpty()) {
						DbDataObject cldAquaculture = cldsAdditional.get(0);
						if (cldAquaculture.getVal(VC.BROODSTOCK_UNITS_LOST) != null) {
							++countBroodStockUnitsCases;
							sumBroodstockUnits += Double
									.parseDouble(cldAquaculture.getVal(VC.BROODSTOCK_UNITS_LOST).toString());
						}
					}
				}
				sumYieldReduction += Double.parseDouble(cld.getVal(VC.YIELD_REDUCTION).toString());
				++countYieldReductionCases;
				sumStdAnnualIncome += Double.parseDouble(cld.getVal(VC.STD_ANNUAL_INCOME).toString());
				String recoveryCost = cld.getVal(VC.RECOVERY_COST).toString();
				if (!recoveryCost.equals("0.00")) {
					sumRecoveryCost += Double.parseDouble(cld.getVal(VC.RECOVERY_COST).toString());
					++countRecoveryCostCases;
				}
			}
		}
		BigDecimal hundred = new BigDecimal(100.00);
		BigDecimal sumYieldReductionBd = new BigDecimal(sumYieldReduction);
		BigDecimal countDisasterClaimsBd = new BigDecimal(countDisasterClaims);
		BigDecimal countYieldReductionCasesBd = new BigDecimal(countYieldReductionCases);
		BigDecimal sumStdAnnualIncomeBd = new BigDecimal(sumStdAnnualIncome);
		BigDecimal countAssetClaimsBd = new BigDecimal(countAssetClaims);
		BigDecimal sumRecoveryCostBd = new BigDecimal(sumRecoveryCost);
		BigDecimal countRecoveryCostCasesBd = new BigDecimal(countRecoveryCostCases);
		BigDecimal sumUnitsBeforeBd = new BigDecimal(sumUnitsBefore);
		BigDecimal sumConfirmedDestroyedUnitsBd = new BigDecimal(sumConfirmedDestroyedUnits);
		BigDecimal sumUnitsBeforeOfPositiveDestroyedUnitsBd = new BigDecimal(sumUnitsBeforeOfPositiveDestroyedUnits);
		BigDecimal sumDamageBd = new BigDecimal(sumDamage);
		BigDecimal sumLossBd = new BigDecimal(sumLoss);
		BigDecimal countBroodStockUnitsCasesBd = new BigDecimal(countBroodStockUnitsCases);
		BigDecimal countConfirmedDestroyedUnitsCasesBd = new BigDecimal(countConfirmedDestroyedUnitsCases);
		BigDecimal countConfirmedDamagedUnitsCasesBd = new BigDecimal(countConfirmedDamagedUnitsCases);
		BigDecimal sumUnitsBeforeOfPositiveDamagedUnitsBd = new BigDecimal(sumUnitsBeforeOfPositiveDamagedUnits);
		averageYieldReduction = checkConstraintsAndDivide(
				checkConstraintsAndDivide(sumYieldReductionBd, countYieldReductionCasesBd), hundred);
		BigDecimal partialProductind10 = new BigDecimal("0");
		BigDecimal sumConfirmedDamagedUnitsBd = new BigDecimal(sumConfirmedDamagedUnits);
		if (aquaculture) {
			partialProductind10 = averageYieldReduction.multiply(new BigDecimal(sumBroodstockUnits));
		} else {
			partialProductind10 = averageYieldReduction.multiply(sumConfirmedDamagedUnitsBd);
		}
		BigDecimal averageStdAnnualIncome = checkConstraintsAndDivide(sumStdAnnualIncomeBd, countAssetClaimsBd);
		BigDecimal partialProductInd13 = sumConfirmedDamagedUnitsBd.multiply(averageYieldReduction)
				.multiply(averageStdAnnualIncome);
		BigDecimal partialProductInd18 = sumConfirmedDamagedUnitsBd.multiply(averageYieldReduction);
		BigDecimal averageRecoveryCost = checkConstraintsAndDivide(sumRecoveryCostBd, countRecoveryCostCasesBd);
		BigDecimal partialProductInd20 = averageRecoveryCost.multiply(sumConfirmedDamagedUnitsBd);
		indicatorValues.add(countDisasterClaimsBd);
		indicatorValues.add(sumUnitsBeforeBd);
		indicatorValues.add(checkConstraintsAndDivide(sumUnitsBeforeBd, countAssetClaimsBd));
		indicatorValues
				.add(checkConstraintsAndDivide(sumConfirmedDestroyedUnitsBd, sumUnitsBeforeOfPositiveDestroyedUnitsBd)
						.multiply(hundred));
		if (!annual) {
			if (aquaculture) {
				indicatorValues.add(checkConstraintsAndDivide(sumDamageBd, countBroodStockUnitsCasesBd));
			} else {
				indicatorValues.add(checkConstraintsAndDivide(sumDamageBd, countConfirmedDestroyedUnitsCasesBd));
			}
		}
		if (aquaculture) {
			indicatorValues
					.add(checkConstraintsAndDivide(countBroodStockUnitsCasesBd, countAssetClaimsBd).multiply(hundred));
		} else {
			indicatorValues.add(checkConstraintsAndDivide(countConfirmedDestroyedUnitsCasesBd, countAssetClaimsBd)
					.multiply(hundred));
		}
		indicatorValues
				.add(checkConstraintsAndDivide(sumConfirmedDestroyedUnitsBd, sumUnitsBeforeBd).multiply(hundred));
		if (!annual) {
			indicatorValues.add(checkConstraintsAndDivide(sumDamageBd, countAssetClaimsBd));
		} else {
			category = subsectorName;
			subsector = VC.codeValue_1;
		}
		//
		indicatorValues.add(checkConstraintsAndDivide(partialProductind10, sumUnitsBeforeOfPositiveDamagedUnitsBd)
				.multiply(hundred));
		if (aquaculture) {
			indicatorValues
					.add(checkConstraintsAndDivide(sumConfirmedDestroyedUnitsBd, sumUnitsBeforeOfPositiveDamagedUnitsBd)
							.multiply(hundred));
		} else {
			indicatorValues
					.add(checkConstraintsAndDivide(sumConfirmedDamagedUnitsBd, sumUnitsBeforeOfPositiveDamagedUnitsBd)
							.multiply(hundred));
		}
		indicatorValues.add(checkConstraintsAndDivide(sumLossBd, countConfirmedDamagedUnitsCasesBd));
		indicatorValues.add(checkConstraintsAndDivide(partialProductInd13, sumUnitsBeforeOfPositiveDamagedUnitsBd)
				.multiply(hundred));
		indicatorValues.add(averageYieldReduction.multiply(hundred));
		indicatorValues.add(
				checkConstraintsAndDivide(countConfirmedDamagedUnitsCasesBd, countDisasterClaimsBd).multiply(hundred));
		indicatorValues.add(checkConstraintsAndDivide(sumConfirmedDamagedUnitsBd, sumUnitsBeforeBd).multiply(hundred));
		indicatorValues.add(checkConstraintsAndDivide(sumLossBd, countDisasterClaimsBd));
		indicatorValues.add(checkConstraintsAndDivide(partialProductInd18, sumUnitsBeforeBd).multiply(hundred));
		indicatorValues.add(checkConstraintsAndDivide(partialProductInd13, sumUnitsBeforeBd));
		//
		if (perrenial) {
			indicatorValues.add(checkConstraintsAndDivide(sumRecoveryCostBd, sumUnitsBeforeOfPositiveDamagedUnitsBd));
			category = subsectorName;
			subsector = VC.codeValue_1;
		} else {
			indicatorValues.add(checkConstraintsAndDivide(partialProductInd20, sumUnitsBeforeOfPositiveDamagedUnitsBd));
		}
		indicatorValues.add(checkConstraintsAndDivide(partialProductInd20, countConfirmedDamagedUnitsCasesBd));
		indicatorValues
				.add(checkConstraintsAndDivide(countRecoveryCostCasesBd, countDisasterClaimsBd).multiply(hundred));
		indicatorValues.add(checkConstraintsAndDivide(partialProductInd20, countDisasterClaimsBd));
		indicatorValues.add(checkConstraintsAndDivide(partialProductInd20, sumUnitsBeforeBd));
		List<String> indicatorCodes = help.getIndicatorCodesList(subsectorName);
		setAllValues(indicatorValues, indicatorCodes, subsector, category, calcDate, calcNumber, disasterId);
		List<DbDataObject> indicators = this.dbw.createDboIndicator(this);
		return indicators;
	}

	/**
	 * Method that creates Json object containg Damage and Loss indicators for
	 * subsector Items
	 * 
	 * @param assetClaims
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public List<DbDataObject> calculateIndicatorsForItems(List<DbDataObject> assetClaims, int countDisasterClaims,
			String subsector, DateTime calcDate, Long calcNumber, Long disasterId) throws SvException {
		HelperMethods help = new HelperMethods();
		List<BigDecimal> indicatorValues = new ArrayList<>();
		int countAssetClaims = 0;
		int countConfirmedDestroyedUnitsCases = 0;
		int countConfirmedDamagedUnitsCases = 0;
		int countRepairCostCases = 0;
		Double sumUnitsBefore = 0.00;
		int sumConfirmedDestroyedUnits = 0;
		int sumConfirmedDamagedUnits = 0;
		Double sumUnitsBeforeOfPositiveDestroyedUnits = 0.00;
		Double sumUnitsBeforeOfPositiveDamagedUnits = 0.00;
		Double sumDamage = 0.00;
		Double sumRepairCost = 0.00;
		for (DbDataObject assetClaim : assetClaims) {
			Long assetClaimId = assetClaim.getObjectId();
			DbDataObject cld = null;
			String destroyedUntis = assetClaim.getVal(VC.DESTROYED_UNITS).toString();
			String damagedUnits = assetClaim.getVal(VC.DAMAGED_UNITS).toString();
			String unitsBefore = assetClaim.getVal(VC.UNITS_BEFORE).toString();
			Double unitsBeforeParsed = Double.parseDouble(unitsBefore);
			DbDataObject claimCalculation = null;
			++countAssetClaims;
			sumUnitsBefore += unitsBeforeParsed;
			sumConfirmedDestroyedUnits += Double.parseDouble(destroyedUntis);
			sumConfirmedDamagedUnits += Double.parseDouble(damagedUnits);
			if (!destroyedUntis.equals("0.00")) {
				sumUnitsBeforeOfPositiveDestroyedUnits += unitsBeforeParsed;
				++countConfirmedDestroyedUnitsCases;
			}
			if (!damagedUnits.equals("0.00")) {
				sumUnitsBeforeOfPositiveDamagedUnits += unitsBeforeParsed;
				++countConfirmedDamagedUnitsCases;
			}
			DbDataArray claimCalculations = svr.getObjectsByParentId(assetClaimId,
					SvReader.getTypeIdByName(VC.CLAIM_CALCULATION), null);
			if (claimCalculations != null && !claimCalculations.isEmpty()) {
				claimCalculation = claimCalculations.get(0);
			}
			if (claimCalculation != null) {
				sumDamage += Double.parseDouble(claimCalculation.getVal(VC.DAMAGE).toString());
			}
			cld = svr.getObjectById((Long) assetClaim.getVal(VC.CLD_OBJECT_ID), SvReader.getTypeIdByName(VC.CLD_BASIC),
					null);
			if (cld != null) {
				DbDataArray cldsAdditional = svr.getObjectsByParentId(cld.getObjectId(),
						SvReader.getTypeIdByName(VC.CLD_ITEMS), null);
				if (cldsAdditional != null && !cldsAdditional.isEmpty()) {
					DbDataObject cldItems = cldsAdditional.get(0);
					if (cldItems.getVal(VC.REPAIR_COST) != null) {
						++countRepairCostCases;
						sumRepairCost += Double.parseDouble(cldItems.getVal(VC.REPAIR_COST).toString());
					}
				}
			}
		}
		BigDecimal hundred = new BigDecimal(100.00);
		BigDecimal sumRepairCostBd = new BigDecimal(sumRepairCost);
		BigDecimal countDisasterClaimsBd = new BigDecimal(countDisasterClaims);
		BigDecimal sumConfirmedDestroyedUnitsBd = new BigDecimal(sumConfirmedDestroyedUnits);
		BigDecimal countAssetClaimsBd = new BigDecimal(countAssetClaims);
		BigDecimal sumUnitsBeforeOfPositiveDamagedUnitsBd = new BigDecimal(sumUnitsBeforeOfPositiveDamagedUnits);
		BigDecimal sumConfirmedDamagedUnitsBd = new BigDecimal(sumConfirmedDamagedUnits);
		BigDecimal countConfirmedDamagedUnitsCasesBd = new BigDecimal(countConfirmedDamagedUnitsCases);
		BigDecimal sumDamageBd = new BigDecimal(sumDamage);
		BigDecimal countConfirmedDestroyedUnitsCasesBd = new BigDecimal(countConfirmedDestroyedUnitsCases);
		BigDecimal sumUnitsBeforeBd = new BigDecimal(sumUnitsBefore);
		BigDecimal sumUnitsBeforeOfPositiveDestroyedUnitsBd = new BigDecimal(sumUnitsBeforeOfPositiveDestroyedUnits);
		BigDecimal countRepairCostCasesBd = new BigDecimal(countRepairCostCases);
		BigDecimal averageRepairCost = checkConstraintsAndDivide(sumRepairCostBd, countRepairCostCasesBd);
		BigDecimal partialProductInd20 = averageRepairCost.multiply(sumConfirmedDestroyedUnitsBd);
		BigDecimal partialProductInd21 = averageRepairCost.multiply(sumConfirmedDamagedUnitsBd);
		indicatorValues.add(countDisasterClaimsBd);
		indicatorValues.add(sumUnitsBeforeBd);
		indicatorValues.add(checkConstraintsAndDivide(sumUnitsBeforeBd, countAssetClaimsBd));
		indicatorValues
				.add(checkConstraintsAndDivide(sumConfirmedDestroyedUnitsBd, sumUnitsBeforeOfPositiveDestroyedUnitsBd)
						.multiply(hundred));
		indicatorValues.add(checkConstraintsAndDivide(sumDamageBd, countConfirmedDestroyedUnitsCasesBd));
		indicatorValues.add(
				checkConstraintsAndDivide(countConfirmedDestroyedUnitsCasesBd, countAssetClaimsBd).multiply(hundred));
		indicatorValues
				.add(checkConstraintsAndDivide(sumConfirmedDestroyedUnitsBd, sumUnitsBeforeBd).multiply(hundred));
		indicatorValues.add(checkConstraintsAndDivide(sumDamageBd, countAssetClaimsBd));
		// 11
		indicatorValues
				.add(checkConstraintsAndDivide(sumConfirmedDamagedUnitsBd, sumUnitsBeforeOfPositiveDamagedUnitsBd)
						.multiply(hundred));
		indicatorValues.add(checkConstraintsAndDivide(sumConfirmedDamagedUnitsBd, sumUnitsBeforeBd).multiply(hundred));
		// 20
		indicatorValues.add(checkConstraintsAndDivide(partialProductInd20, sumUnitsBeforeOfPositiveDamagedUnitsBd));
		indicatorValues.add(checkConstraintsAndDivide(partialProductInd21, countConfirmedDamagedUnitsCasesBd));
		indicatorValues.add(checkConstraintsAndDivide(countRepairCostCasesBd, countDisasterClaimsBd).multiply(hundred));
		indicatorValues.add(checkConstraintsAndDivide(partialProductInd20, countDisasterClaimsBd));
		indicatorValues.add(checkConstraintsAndDivide(partialProductInd21, sumUnitsBeforeBd));

		List<String> indicatorCodes = help.getIndicatorCodesList(subsector);
		setAllValues(indicatorValues, indicatorCodes, VC.codeValue_6, VC.FULL, calcDate, calcNumber, disasterId);
		List<DbDataObject> indicators = this.dbw.createDboIndicator(this);
		return indicators;
	}

	/**
	 * Method that creates JSON object containing Damage and Loss indicators for
	 * subsector Forestry
	 * 
	 * @param assetClaims
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public List<DbDataObject> calculateIndicatorsForForestry(List<DbDataObject> assetClaims, int countDisasterClaims,
			String subsector, DateTime calcDate, Long calcNumber, Long disasterId) throws SvException {
		HelperMethods help = new HelperMethods();
		List<BigDecimal> indicatorValues = new ArrayList<>();
		int countAssetClaims = 0;
		int countConfirmedDestroyedUnitsCases = 0;
		int countConfirmedDamagedUnitsCases = 0;
		int countReducedStvValCases = 0;
		int countRecoveryCostCases = 0;
		Double sumUnitsBefore = 0.00;
		int sumConfirmedDamagedUnits = 0;
		Double sumUnitsBeforeOfPositiveDamagedUnits = 0.00;
		Double sumLoss = 0.00;
		int sumStdAnnualIncome = 0;
		int sumRecoveryCost = 0;
		Double sumReducedStdVal = 0.00;
		int sumShortRunUnits = 0;
		BigDecimal averageReducedStdVal = new BigDecimal("0");
		for (DbDataObject assetClaim : assetClaims) {
			Long assetClaimId = assetClaim.getObjectId();
			DbDataObject cld = null;
			DbDataObject cldForestry = null;
			String destroyedUntis = assetClaim.getVal(VC.DESTROYED_UNITS).toString();
			String damagedUnits = assetClaim.getVal(VC.DAMAGED_UNITS).toString();
			Double damagedUnitsParsed = Double.parseDouble(damagedUnits);
			String unitsBefore = assetClaim.getVal(VC.UNITS_BEFORE).toString();
			Double unitsBeforeParsed = Double.parseDouble(unitsBefore);
			DbDataObject claimCalculation = null;
			++countAssetClaims;
			sumUnitsBefore += unitsBeforeParsed;
			sumConfirmedDamagedUnits += damagedUnitsParsed;
			if (!destroyedUntis.equals("0.00")) {
				++countConfirmedDestroyedUnitsCases;
			}
			if (!damagedUnits.equals("0.00")) {
				sumUnitsBeforeOfPositiveDamagedUnits += unitsBeforeParsed;
				++countConfirmedDamagedUnitsCases;
			}
			DbDataArray claimCalculations = svr.getObjectsByParentId(assetClaimId,
					SvReader.getTypeIdByName(VC.CLAIM_CALCULATION), null);
			if (claimCalculations != null && !claimCalculations.isEmpty()) {
				claimCalculation = claimCalculations.get(0);
			}
			if (claimCalculation != null) {
				sumLoss += Double.parseDouble(claimCalculation.getVal(VC.LOSS).toString());
			}
			cld = svr.getObjectById((Long) assetClaim.getVal(VC.CLD_OBJECT_ID), SvReader.getTypeIdByName(VC.CLD_BASIC),
					null);
			if (cld != null) {
				DbDataArray cldsAdditional = svr.getObjectsByParentId(cld.getObjectId(),
						SvReader.getTypeIdByName(VC.CLD_FORESTRY), null);
				if (cldsAdditional != null && !cldsAdditional.isEmpty()) {
					cldForestry = cldsAdditional.get(0);
					if (cldForestry.getVal(VC.DECREASE_SHARE) != null) {
						++countReducedStvValCases;
						sumReducedStdVal += Double.parseDouble(cldForestry.getVal(VC.DECREASE_SHARE).toString());
					}
				}
				sumStdAnnualIncome += Double.parseDouble(cld.getVal(VC.STD_ANNUAL_INCOME).toString());
				String recoveryCost = cld.getVal(VC.RECOVERY_COST).toString();
				if (!recoveryCost.equals("0.00")) {
					sumRecoveryCost += Double.parseDouble(cld.getVal(VC.RECOVERY_COST).toString());
					++countRecoveryCostCases;
					sumShortRunUnits += damagedUnitsParsed;
				}
			}
		}
		BigDecimal hundred = new BigDecimal(100.00);
		BigDecimal sumReducedStdValBd = new BigDecimal(sumReducedStdVal);
		BigDecimal sumStdAnnualIncomeBd = new BigDecimal(sumStdAnnualIncome);
		BigDecimal countAssetClaimsBd = new BigDecimal(countAssetClaims);
		BigDecimal countDisasterClaimsBd = new BigDecimal(countDisasterClaims);
		BigDecimal sumUnitsBeforeBd = new BigDecimal(sumUnitsBefore);
		BigDecimal sumUnitsBeforeOfPositiveDamagedUnitsBd = new BigDecimal(sumUnitsBeforeOfPositiveDamagedUnits);
		BigDecimal sumRecoveryCostBd = new BigDecimal(sumRecoveryCost);
		BigDecimal countRecoveryCostCasesBd = new BigDecimal(countRecoveryCostCases);
		BigDecimal countConfirmedDamagedUnitsCasesBd = new BigDecimal(countConfirmedDamagedUnitsCases);
		BigDecimal sumLossBd = new BigDecimal(sumLoss);
		BigDecimal countReducedStvValCasesBd = new BigDecimal(countReducedStvValCases);
		averageReducedStdVal = checkConstraintsAndDivide(
				checkConstraintsAndDivide(sumReducedStdValBd, countReducedStvValCasesBd), hundred);
		BigDecimal sumConfirmedDamagedUnitsBd = new BigDecimal(sumConfirmedDamagedUnits);
		BigDecimal partialProductind10 = averageReducedStdVal.multiply(sumConfirmedDamagedUnitsBd);
		BigDecimal averageStdAnnualIncome = checkConstraintsAndDivide(sumStdAnnualIncomeBd, countAssetClaimsBd);
		BigDecimal partialProductInd13 = sumConfirmedDamagedUnitsBd.multiply(averageStdAnnualIncome)
				.multiply(averageReducedStdVal);
		BigDecimal partialProductInd18 = sumConfirmedDamagedUnitsBd.multiply(averageReducedStdVal);
		BigDecimal averageRecoveryCost = checkConstraintsAndDivide(sumRecoveryCostBd, countRecoveryCostCasesBd);
		BigDecimal partialQuotient12 = checkConstraintsAndDivide(sumLossBd, countConfirmedDamagedUnitsCasesBd);
		BigDecimal indicator20Sum = partialQuotient12.add(new BigDecimal(countConfirmedDestroyedUnitsCases));
		BigDecimal partialProduct23 = averageRecoveryCost.multiply(new BigDecimal(sumShortRunUnits));
		indicatorValues.add(countDisasterClaimsBd);
		indicatorValues.add(sumUnitsBeforeBd);
		indicatorValues.add(checkConstraintsAndDivide(sumUnitsBeforeBd, countAssetClaimsBd));
		// 10
		indicatorValues.add(checkConstraintsAndDivide(partialProductind10, sumUnitsBeforeOfPositiveDamagedUnitsBd)
				.multiply(hundred));
		indicatorValues
				.add(checkConstraintsAndDivide(sumConfirmedDamagedUnitsBd, sumUnitsBeforeOfPositiveDamagedUnitsBd)
						.multiply(hundred));
		indicatorValues.add(indicator20Sum);
		indicatorValues.add(checkConstraintsAndDivide(partialProductInd13, sumUnitsBeforeOfPositiveDamagedUnitsBd));
		indicatorValues.add(averageReducedStdVal.multiply(hundred));
		indicatorValues.add(
				checkConstraintsAndDivide(countConfirmedDamagedUnitsCasesBd, countDisasterClaimsBd).multiply(hundred));
		indicatorValues.add(checkConstraintsAndDivide(sumConfirmedDamagedUnitsBd, sumUnitsBeforeBd).multiply(hundred));
		indicatorValues.add(checkConstraintsAndDivide(sumLossBd, countDisasterClaimsBd).multiply(hundred));
		indicatorValues.add(checkConstraintsAndDivide(partialProductInd18, sumUnitsBeforeBd));
		indicatorValues.add(checkConstraintsAndDivide(partialProductInd13, sumUnitsBeforeBd));
		// 22
		indicatorValues
				.add(checkConstraintsAndDivide(countRecoveryCostCasesBd, countDisasterClaimsBd).multiply(hundred));
		indicatorValues.add(checkConstraintsAndDivide(partialProduct23, countDisasterClaimsBd));
		indicatorValues.add(checkConstraintsAndDivide(partialProduct23, sumUnitsBeforeBd));

		List<String> indicatorCodes = help.getIndicatorCodesList(subsector);
		setAllValues(indicatorValues, indicatorCodes, VC.codeValue_5, VC.FULL, calcDate, calcNumber, disasterId);
		List<DbDataObject> indicators = this.dbw.createDboIndicator(this);
		return indicators;
	}

	/**
	 * Method that sets all values gathered before
	 * 
	 * @param indicatorValues
	 * @param indicatorCodes
	 * @param subsector
	 * @param category
	 * @param calcDate
	 * @param calcNumber
	 */
	private void setAllValues(List<BigDecimal> indicatorValues, List<String> indicatorCodes, String subsector,
			String category, DateTime calcDate, Long calcNumber, Long parentId) {
		this.subsector = subsector;
		this.category = category;
		this.parentId = parentId;
		this.calcDate = calcDate;
		this.calcNumber = calcNumber;
		this.indicatorCodes = indicatorCodes;
		this.indicatorValues = indicatorValues;
	}

	/*
	 * /** Method that fetches all indicator rows from DATABASE
	 * 
	 * @param disasterId
	 * 
	 * @param svr
	 * 
	 * @return
	 * 
	 * @throws SvException
	 */
	/*
	 * public DbDataArray getAllIndicatorDatesAndCalcNumbers(Long disasterId,
	 * SvReader svr) throws SvException { DbDataArray result = null;
	 * DbSearchExpression dbse = new DbSearchExpression(); DbSearchCriterion dbCrit1
	 * = new DbSearchCriterion(VC.INDICATOR_CODE,
	 * DbSearchCriterion.DbCompareOperand.EQUAL, VC.codeValue_1); DbSearchCriterion
	 * dbCrit2 = new DbSearchCriterion(VC.PARENT_ID,
	 * DbSearchCriterion.DbCompareOperand.EQUAL, disasterId);
	 * dbse.addDbSearchItem(dbCrit1).addDbSearchItem(dbCrit2); DbQueryObject query =
	 * new DbQueryObject(SvReader.getDbtByName(VC.DL_INDICATORS), dbse, null, null);
	 * ArrayList<String> orderBy = new ArrayList<String>(); orderBy.add(VC.PKID +
	 * " " + VC.DESC); query.setOrderByFields(orderBy); result =
	 * svr.getObjects(query, 100, 0); return result; }
	 */
	/**
	 * Method that generates calculatio number per Disaster
	 * 
	 * @param disasterId
	 * @param parentCore
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public Long generateCalculationNumber(Long disasterId) throws SvException {
		String calculationnumber = VC.EMPTY_STRING;
		if (svr != null) {
			String seq = "";
			Long seqId = svs.getSeqNextVal(disasterId.toString(), false);
			seq = String.format("%06d", Integer.valueOf(seqId.toString()));
			calculationnumber = disasterId + "000" + seq;
			svs.dbCommit();
		}
		return Long.parseLong(calculationnumber);
	}

	/**
	 * Method that checks if a subsector has associated indicators
	 * 
	 * @param parentId
	 * @param calcNumber
	 * @param subsector
	 * @param category
	 * @return
	 * @throws SvException
	 */
	public Boolean getIndicatorsPerSubsectorAndCalcNumber(Long calcNumber, String subsector, String category)
			throws SvException {
		DbDataArray result = new DbDataArray();
		DbSearchExpression dbse = new DbSearchExpression();
		DbSearchCriterion dbCrit1 = new DbSearchCriterion(VC.CALC_NUMBER, DbSearchCriterion.DbCompareOperand.EQUAL,
				calcNumber);
		DbSearchCriterion dbCrit2 = null;
		if (subsector.equals(VC.codeValue_1)) {
			dbCrit2 = new DbSearchCriterion(VC.CATEGORY, DbSearchCriterion.DbCompareOperand.EQUAL, category);
		} else {
			dbCrit2 = new DbSearchCriterion(VC.SUBSECTOR, DbSearchCriterion.DbCompareOperand.EQUAL, subsector);
		}
		dbse.addDbSearchItem(dbCrit1).addDbSearchItem(dbCrit2);
		result = svr.getObjects(dbse, SvReader.getTypeIdByName(VC.DL_INDICATORS), null, 0, 0);
		if (result != null && result.size() > 0) {
			return true;
		} else {
			return false;
		}
	}

	/**
	 * Method that fills JsonArray with Json Objects from the eligible subsector
	 * 
	 * @param jArray
	 * @param flag
	 * @param name
	 */
	public void fillJsonArrayWithEligibleSubsectors(JsonArray jArray, Boolean flag, String name, String proceedValue) {
		if (flag) {
			JsonObject jobj = new JsonObject();
			jobj.addProperty(VC.SVAROG_CODES + VC.DOT + VC.LABEL_CODE, name);
			jobj.addProperty(VC.PROCEED, proceedValue);
			jArray.add(jobj);
		}
	}

	/**
	 * Method that fetches DL INDICATORS from DATABASE for multiple chosen
	 * subsectors
	 * 
	 * @param formVals
	 * @return
	 * @throws SvException
	 */
	public DbDataArray fetchIndicatorsWithMultipleFilters(MultivaluedMap<String, String> formVals,
			DLIndicators indicators, ResponseHandler jrh) throws SvException {
		DbDataArray fetchedIndicators = new DbDataArray();
		DbSearchCriterion dbCrit2 = null;
		DbSearchCriterion dbCrit3 = null;
		DbSearchCriterion dbCrit4 = null;
		DbSearchCriterion dbCrit5 = null;
		DbSearchCriterion dbCrit6 = null;
		DbSearchCriterion dbCrit7 = null;
		Boolean noSelected = true;
		Long calcNumber = Long.parseLong(formVals.get(VC.CALC_NUMBER).get(0).toString());

		DbSearchExpression finalExpression = new DbSearchExpression();
		DbSearchExpression dbse = new DbSearchExpression();
		DbSearchCriterion dbCrit1 = new DbSearchCriterion(VC.CALC_NUMBER, DbSearchCriterion.DbCompareOperand.EQUAL,
				calcNumber);
		if (formVals.get(VC.LIVESTOCK) != null && formVals.get(VC.LIVESTOCK).get(0).equals(VC.TRUE)) {
			dbCrit2 = new DbSearchCriterion(VC.SUBSECTOR, DbSearchCriterion.DbCompareOperand.EQUAL, VC.codeValue_2);
			dbCrit2.setNextCritOperand(DbLogicOperand.OR.toString());
			noSelected = false;
		}
		if (formVals.get(VC.AQUACULTURE) != null && formVals.get(VC.AQUACULTURE).get(0).equals(VC.TRUE)) {
			dbCrit3 = new DbSearchCriterion(VC.SUBSECTOR, DbSearchCriterion.DbCompareOperand.EQUAL, VC.codeValue_3);
			dbCrit3.setNextCritOperand(DbLogicOperand.OR.toString());
			noSelected = false;
		}
		if (formVals.get(VC.FORESTRY) != null && formVals.get(VC.FORESTRY).get(0).equals(VC.TRUE)) {
			dbCrit4 = new DbSearchCriterion(VC.SUBSECTOR, DbSearchCriterion.DbCompareOperand.EQUAL, VC.codeValue_5);
			dbCrit4.setNextCritOperand(DbLogicOperand.OR.toString());
			noSelected = false;
		}
		if (formVals.get(VC.ITEMS) != null && formVals.get(VC.ITEMS).get(0).equals(VC.TRUE)) {
			dbCrit5 = new DbSearchCriterion(VC.SUBSECTOR, DbSearchCriterion.DbCompareOperand.EQUAL, VC.codeValue_6);
			dbCrit5.setNextCritOperand(DbLogicOperand.OR.toString());
			noSelected = false;
		}
		if (formVals.get("ANNUAL_CROPS") != null && formVals.get("ANNUAL_CROPS").get(0).equals(VC.TRUE)) {
			dbCrit6 = new DbSearchCriterion(VC.CATEGORY, DbSearchCriterion.DbCompareOperand.EQUAL, VC.ANNUAL);
			dbCrit6.setNextCritOperand(DbLogicOperand.OR.toString());
			noSelected = false;
		}
		if (formVals.get("PERRENIAL_CROPS") != null && formVals.get("PERRENIAL_CROPS").get(0).equals(VC.TRUE)) {
			dbCrit7 = new DbSearchCriterion(VC.CATEGORY, DbSearchCriterion.DbCompareOperand.EQUAL, VC.PERRENIAL);
			noSelected = false;
		}

		if (noSelected) {
			jrh.create(MessageType.ERROR, I18n.getText(VC.dala_error_entity_is_linked),
					I18n.getText(VC.dala_error_no_subsector_selected), new JsonObject());
		} else {
			if (dbCrit2 != null) {
				dbse.addDbSearchItem(dbCrit2);
			}
			if (dbCrit3 != null) {
				dbse.addDbSearchItem(dbCrit3);
			}
			if (dbCrit4 != null) {
				dbse.addDbSearchItem(dbCrit4);
			}
			if (dbCrit5 != null) {
				dbse.addDbSearchItem(dbCrit5);
			}
			if (dbCrit6 != null) {
				dbse.addDbSearchItem(dbCrit6);
			}
			if (dbCrit7 != null) {
				dbse.addDbSearchItem(dbCrit7);
			}
			finalExpression.addDbSearchItem(dbCrit1).addDbSearchItem(dbse);
			DbQueryObject query = new DbQueryObject(SvReader.getDbtByName(VC.DL_INDICATORS), finalExpression, null,
					null);
			ArrayList<String> orderBy = new ArrayList<String>();
			orderBy.add(VC.PKID);
			query.setOrderByFields(orderBy);
			fetchedIndicators = svr.getObjects(query, 200, 0);
		}
		return fetchedIndicators;
	}

	/**
	 * Method that creates a JsonArray of indicator values
	 * 
	 * @param fetchedIndicators
	 * @param localeId
	 * @return
	 */
	public JsonArray createJsonOfIndicators(DbDataArray fetchedIndicators, String localeId) {
		JsonArray jArry = new JsonArray();
		List<String> jsonKeys = getIndicatorLabels(localeId);
		JsonObject annualCropsIndicators = new JsonObject();
		JsonObject perrenialCropsIndicators = new JsonObject();
		JsonObject livestockIndicators = new JsonObject();
		JsonObject aquacultureIndicators = new JsonObject();
		JsonObject forestryIndicators = new JsonObject();
		JsonObject itemsIndicators = new JsonObject();
		for (DbDataObject indicator : fetchedIndicators.getItems()) {
			String subsector = indicator.getVal(VC.SUBSECTOR).toString();
			switch (subsector) {
			case VC.codeValue_1:
				if (indicator.getVal(VC.CATEGORY).toString().equals(VC.ANNUAL)) {
					fillJsonObjectWithValues(annualCropsIndicators, indicator, jsonKeys);
				} else {
					fillJsonObjectWithValues(perrenialCropsIndicators, indicator, jsonKeys);
				}
				break;
			case VC.codeValue_2:
				fillJsonObjectWithValues(livestockIndicators, indicator, jsonKeys);
				break;
			case VC.codeValue_3:
				fillJsonObjectWithValues(aquacultureIndicators, indicator, jsonKeys);
				break;
			case VC.codeValue_5:
				fillJsonObjectWithValues(forestryIndicators, indicator, jsonKeys);
				break;
			case VC.codeValue_6:
				fillJsonObjectWithValues(itemsIndicators, indicator, jsonKeys);
				break;
			}
		}
		JsonObject annualCropsIndicatorsOuter = new JsonObject();
		annualCropsIndicatorsOuter.add("dala.annual", annualCropsIndicators);
		JsonObject perrenialCropsIndicatorsOuter = new JsonObject();
		perrenialCropsIndicatorsOuter.add("dala.perennial", perrenialCropsIndicators);
		JsonObject livestockIndicatorsOuter = new JsonObject();
		livestockIndicatorsOuter.add("dala.livestock", livestockIndicators);
		JsonObject aquacultureIndicatorsOuter = new JsonObject();
		aquacultureIndicatorsOuter.add("dala.aquaculture", aquacultureIndicators);
		JsonObject forestryIndicatorsOuter = new JsonObject();
		forestryIndicatorsOuter.add("dala.forestry", forestryIndicators);
		JsonObject itemsIndicatorsOuter = new JsonObject();
		itemsIndicatorsOuter.add("dala.items", itemsIndicators);

		jArry.add(annualCropsIndicatorsOuter);
		jArry.add(perrenialCropsIndicatorsOuter);
		jArry.add(livestockIndicatorsOuter);
		jArry.add(aquacultureIndicatorsOuter);
		jArry.add(forestryIndicatorsOuter);
		jArry.add(itemsIndicatorsOuter);
		return jArry;
	}

	/**
	 * Method that return a list of all indicator names for a given locale Id
	 * 
	 */
	public List<String> getIndicatorLabels(String localeId) {
		List<String> indicatorLabels = new ArrayList<>();
		indicatorLabels.add(VC.EMPTY_STRING);
		indicatorLabels.add(I18n.getText(localeId, "indicator.1"));
		indicatorLabels.add(I18n.getText(localeId, "indicator.2"));
		indicatorLabels.add(VC.EMPTY_STRING);
		indicatorLabels.add(I18n.getText(localeId, "indicator.4"));
		indicatorLabels.add(I18n.getText(localeId, "indicator.5"));
		indicatorLabels.add(I18n.getText(localeId, "indicator.6"));
		indicatorLabels.add(I18n.getText(localeId, "indicator.7"));
		indicatorLabels.add(I18n.getText(localeId, "indicator.8"));
		indicatorLabels.add(I18n.getText(localeId, "indicator.9"));
		indicatorLabels.add(I18n.getText(localeId, "indicator.10"));
		indicatorLabels.add(I18n.getText(localeId, "indicator.11"));
		indicatorLabels.add(I18n.getText(localeId, "indicator.12"));
		indicatorLabels.add(I18n.getText(localeId, "indicator.13"));
		indicatorLabels.add(I18n.getText(localeId, "indicator.14"));
		indicatorLabels.add(I18n.getText(localeId, "indicator.15"));
		indicatorLabels.add(I18n.getText(localeId, "indicator.16"));
		indicatorLabels.add(I18n.getText(localeId, "indicator.17"));
		indicatorLabels.add(I18n.getText(localeId, "indicator.18"));
		indicatorLabels.add(I18n.getText(localeId, "indicator.19"));
		indicatorLabels.add(I18n.getText(localeId, "indicator.20"));
		indicatorLabels.add(I18n.getText(localeId, "indicator.21"));
		indicatorLabels.add(I18n.getText(localeId, "indicator.22"));
		indicatorLabels.add(I18n.getText(localeId, "indicator.23"));
		indicatorLabels.add(I18n.getText(localeId, "indicator.24"));
		return indicatorLabels;
	}

	/**
	 * Method that fill Json object with translated keys
	 * 
	 * 
	 * @param jObj
	 * @param indicator
	 * @param jsonKeys
	 */
	public void fillJsonObjectWithValues(JsonObject jObj, DbDataObject indicator, List<String> jsonKeys) {
		String indicatorCode = indicator.getVal(VC.INDICATOR_CODE).toString();
		String value = indicator.getVal(VC.VALUE).toString();
		String translatedCode = jsonKeys.get(Integer.parseInt(indicatorCode));
		switch (indicatorCode) {
		case VC.codeValue_5:
		case VC.codeValue_7:
		case VC.codeValue_8:
		case VC.codeValue_10:
		case VC.codeValue_11:
		case VC.codeValue_14:
		case VC.codeValue_15:
		case VC.codeValue_16:
		case VC.codeValue_18:
		case VC.codeValue_22:
			value = value + " %";
			jObj.addProperty(translatedCode, value);
			break;
		case VC.codeValue_6:
		case VC.codeValue_9:
		case VC.codeValue_12:
		case VC.codeValue_13:
		case VC.codeValue_17:
		case VC.codeValue_19:
		case VC.codeValue_20:
		case VC.codeValue_21:
		case VC.codeValue_23:
		case VC.codeValue_24:
			value = "֏ " + value;
			jObj.addProperty(translatedCode, value);
			break;
		default:
			jObj.addProperty(translatedCode, Double.parseDouble(value));
		}

	}

	/**
	 * Method that releases all svCore instances
	 * 
	 */
	public void closeResources() {
		if (svr != null) {
			svr.close();
		}
		if (svw != null) {
			svw.close();
		}
		if (svs != null) {
			svs.close();
		}
	}
}
