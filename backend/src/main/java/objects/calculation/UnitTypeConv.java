package objects.calculation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.prtech.pdna.VC;
import com.prtech.svarog_common.DbDataObject;

public class UnitTypeConv {

	static final Logger log4j = LogManager.getLogger(UnitTypeConv.class.getName());
	public String category;
	public String unit_1;
	public String unit_2;
	public String calc_operator;
	public String calc_value;

	public UnitTypeConv() {
	}

	public UnitTypeConv(String category, String unit1, String unit2, String operator, String value) {
		this.category = category;
		this.unit_1 = unit1;
		this.unit_2 = unit2;
		this.calc_operator = operator;
		this.calc_value = value;
	}

	/**
	 * @param obj
	 * @param conv
	 * @return
	 */
	static DbDataObject setValues(DbDataObject obj, DbDataObject conv) {
		obj.setVal(VC.CATEGORY, conv.getVal(VC.CATEGORY));
		obj.setVal(VC.UNIT_1, conv.getVal(VC.UNIT_1));
		obj.setVal(VC.UNIT_2, conv.getVal(VC.UNIT_2));
		obj.setVal(VC.CALC_OPERATOR, conv.getVal(VC.CALC_OPERATOR));
		obj.setVal(VC.CALC_VALUE, conv.getVal(VC.CALC_VALUE));
		return obj;
	}

	static DbDataObject setValues(DbDataObject obj, UnitTypeConv conv) {
		obj.setVal(VC.CATEGORY, conv.category);
		obj.setVal(VC.UNIT_1, conv.unit_1);
		obj.setVal(VC.UNIT_2, conv.unit_2);
		obj.setVal(VC.CALC_OPERATOR, conv.calc_operator);
		obj.setVal(VC.CALC_VALUE, conv.calc_value);
		return obj;
	}

	static UnitTypeConv setValue(UnitTypeConv conv, String field, Object value) {
		switch (field) {
		case VC.CATEGORY:
			conv.category = value.toString();
			break;
		case VC.UNIT_1:
			conv.unit_1 = value.toString();
			break;
		case VC.UNIT_2:
			conv.unit_2 = value.toString();
			break;
		case VC.CALC_OPERATOR:
			conv.calc_operator = value.toString();
			break;
		case VC.CALC_VALUE:
			conv.calc_value = value.toString();
			break;
		default:
			break;
		}
		return conv;
	}
}
