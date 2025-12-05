package objects.calculation;

import java.math.BigDecimal;
import java.math.BigInteger;

import com.prtech.svarog_common.SvCalculator;

public class SvCalculatorExpression extends SvCalculator {

	@Override
	public void initCalc() {
		// TODO Auto-generated method stub
	}

	@Override
	public void saveCalc() {
		// TODO Auto-generated method stub
	}

	@Override
	public BigDecimal doCalc(BigDecimal currentValue) {
		return currentValue;
	}

	@Override
	public boolean shouldCalc() {
		// TODO Auto-generated method stub
		return true;
	}

	@Override
	public BigDecimal preCalc(BigDecimal currentValue) {
		// we don't pre-calc.
		return currentValue;
	}

	@Override
	public BigDecimal postCalc(BigDecimal currentValue) {
		// we don't post-calc.
		return currentValue;
	}

	@Override
	public String getCalculatorName() {
		// TODO Auto-generated method stub
		return "FullExpression";
	}

	protected Object sumTwoValues(Object val1, Object val2) throws Exception {
		SvCalculator result = new SvCalculatorExpression();
		SvCalculatorVal calcVal1 = new SvCalculatorVal(getBigDecimal(val1));
		SvCalculatorVal calcVal2 = new SvCalculatorVal(getBigDecimal(val2));
		result.addSubCalc(calcVal1);
		result.addSubCalc(calcVal2);
		return result.calculate();
	}

	protected Object sumThreeValues(Object val1, Object val2, Object val3) throws Exception {
		SvCalculator result = new SvCalculatorExpression();
		SvCalculatorVal calcVal1 = new SvCalculatorVal(getBigDecimal(val1));
		SvCalculatorVal calcVal2 = new SvCalculatorVal(getBigDecimal(val2));
		SvCalculatorVal calcVal3 = new SvCalculatorVal(getBigDecimal(val3));
		result.addSubCalc(calcVal1);
		result.addSubCalc(calcVal2);
		result.addSubCalc(calcVal3);
		return result.calculate();
	}

	protected Object multiplyTwoValues(Object val1, Object val2) throws Exception {
		SvCalculator result = new SvCalculatorExpression();
		SvCalculatorVal calcVal1 = new SvCalculatorVal(getBigDecimal(val1));
		SvCalculatorVal calcVal2 = new SvCalculatorVal(getBigDecimal(val2));
		calcVal1.setNextCalcOperand(SvCalcOperator.MULTIPLY);
		result.addSubCalc(calcVal1);
		result.addSubCalc(calcVal2);
		return result.calculate();
	}

	protected Object multiplyThreeValues(Object val1, Object val2, Object val3) throws Exception {
		SvCalculator result = new SvCalculatorExpression();
		SvCalculatorVal calcVal1 = new SvCalculatorVal(getBigDecimal(val1));
		SvCalculatorVal calcVal2 = new SvCalculatorVal(getBigDecimal(val2));
		SvCalculatorVal calcVal3 = new SvCalculatorVal(getBigDecimal(val3));
		calcVal1.setNextCalcOperand(SvCalcOperator.MULTIPLY);
		calcVal2.setNextCalcOperand(SvCalcOperator.MULTIPLY);
		result.addSubCalc(calcVal1);
		result.addSubCalc(calcVal2);
		result.addSubCalc(calcVal3);
		return result.calculate();
	}

	protected Object multiplyFourValues(Object val1, Object val2, Object val3, Object val4) throws Exception {
		SvCalculator result = new SvCalculatorExpression();
		SvCalculatorVal calcVal1 = new SvCalculatorVal(getBigDecimal(val1));
		SvCalculatorVal calcVal2 = new SvCalculatorVal(getBigDecimal(val2));
		SvCalculatorVal calcVal3 = new SvCalculatorVal(getBigDecimal(val3));
		SvCalculatorVal calcVal4 = new SvCalculatorVal(getBigDecimal(val4));
		calcVal1.setNextCalcOperand(SvCalcOperator.MULTIPLY);
		calcVal2.setNextCalcOperand(SvCalcOperator.MULTIPLY);
		calcVal3.setNextCalcOperand(SvCalcOperator.MULTIPLY);
		result.addSubCalc(calcVal1);
		result.addSubCalc(calcVal2);
		result.addSubCalc(calcVal3);
		result.addSubCalc(calcVal4);
		return result.calculate();
	}

	protected Object divideTwoValues(Object val1, Object val2) throws Exception {
		Object calc = null;
		BigDecimal bd_val2 = new BigDecimal(val2.toString());
		BigDecimal zero = new BigDecimal("0.00");
		if (!bd_val2.equals(zero)) {
			SvCalculator result = new SvCalculatorExpression();
			SvCalculatorVal calcVal1 = new SvCalculatorVal(getBigDecimal(val1));
			SvCalculatorVal calcVal2 = new SvCalculatorVal(getBigDecimal(val2));
			calcVal1.setNextCalcOperand(SvCalcOperator.DIVIDE);
			result.addSubCalc(calcVal1);
			result.addSubCalc(calcVal2);
			calc = result.calculate();
		} else {
			calc = val2;
		}
		return calc;
	}

	protected Object substractTwoValues(Object val1, Object val2) throws Exception {
		SvCalculator result = new SvCalculatorExpression();
		SvCalculatorVal calcVal1 = new SvCalculatorVal(getBigDecimal(val1));
		SvCalculatorVal calcVal2 = new SvCalculatorVal(getBigDecimal(val2));
		calcVal1.setNextCalcOperand(SvCalcOperator.SUBSTRACT);
		result.addSubCalc(calcVal1);
		result.addSubCalc(calcVal2);
		return result.calculate();
	}

	protected Object multiplyTwoValuesAndSubstractOneValue(Object val1, Object val2, Object val3) throws Exception {
		SvCalculator result = new SvCalculatorExpression();
		SvCalculatorVal calcVal1 = new SvCalculatorVal(getBigDecimal(val1));
		SvCalculatorVal calcVal2 = new SvCalculatorVal(getBigDecimal(val2));
		SvCalculatorVal calcVal3 = new SvCalculatorVal(getBigDecimal(val3));
		calcVal1.setNextCalcOperand(SvCalcOperator.MULTIPLY);
		calcVal2.setNextCalcOperand(SvCalcOperator.SUBSTRACT);
		result.addSubCalc(calcVal1);
		result.addSubCalc(calcVal2);
		result.addSubCalc(calcVal3);
		return result.calculate();
	}

	// never use this method if you divide 0/0
	protected Object multiplyTwoValuesAndDivideOneValue(Object val1, Object val2, Object val3) throws Exception {
		Object calc = null;
		BigDecimal bd_val3 = new BigDecimal(val3.toString());
		BigDecimal zero = new BigDecimal("0.00");
		if (!bd_val3.equals(zero)) {
			SvCalculator result = new SvCalculatorExpression();
			SvCalculatorVal calcVal1 = new SvCalculatorVal(getBigDecimal(val1));
			SvCalculatorVal calcVal2 = new SvCalculatorVal(getBigDecimal(val2));
			SvCalculatorVal calcVal3 = new SvCalculatorVal(getBigDecimal(val3));
			calcVal1.setNextCalcOperand(SvCalcOperator.MULTIPLY);
			calcVal2.setNextCalcOperand(SvCalcOperator.DIVIDE);
			result.addSubCalc(calcVal1);
			result.addSubCalc(calcVal2);
			result.addSubCalc(calcVal3);
			calc = result.calculate();
		} else {
			calc = val3;
		}
		return calc;
	}

	/**
	 * Method that casts OBJECT into BIGDECIMAL
	 * 
	 * @param value - value from OBJECT class that needs to be casted
	 * @return
	 */
	public static BigDecimal getBigDecimal(Object value) {
		BigDecimal ret = null;
		if (value != null) {
			if (value instanceof BigDecimal) {
				ret = (BigDecimal) value;
			} else if (value instanceof String) {
				ret = new BigDecimal((String) value);
			} else if (value instanceof BigInteger) {
				ret = new BigDecimal((BigInteger) value);
			} else if (value instanceof Number) {
				ret = new BigDecimal(((Number) value).doubleValue());
			} else {
				throw new ClassCastException("Not possible to coerce [" + value + "] from class " + value.getClass()
						+ " into a BigDecimal.");
			}
		} else {
			ret = new BigDecimal(((Number) 0.00).doubleValue());
		}
		return ret;
	}

}