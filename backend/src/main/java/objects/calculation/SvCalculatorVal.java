package objects.calculation;

import java.math.BigDecimal;
import com.prtech.svarog_common.SvCalculator;

public class SvCalculatorVal extends SvCalculator {

	BigDecimal val;

	public SvCalculatorVal(BigDecimal val) {
		this.val = val;
	}

	@Override
	public BigDecimal doCalc(BigDecimal currentValue) {
		// TODO Auto-generated method stub
		return this.val;
	}

	@Override
	public void initCalc() {
		// TODO Auto-generated method stub
	}

	@Override
	public void saveCalc() {
		// TODO Auto-generated method stub
	}

	@Override
	public boolean shouldCalc() {
		// TODO Auto-generated method stub
		return true;
	}

	@Override
	public BigDecimal preCalc(BigDecimal val) {
		// we don't pre-calc.
		return val;
	}

	@Override
	public BigDecimal postCalc(BigDecimal currentValue) {
		// we don't post-calc.
		return currentValue;
	}

	@Override
	public String getCalculatorName() {
		// TODO Auto-generated method stub
		return "Calculator";
	}

}
