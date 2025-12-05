package objects.calculation;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.prtech.pdna.DbReader;
import com.prtech.pdna.VC;
import com.prtech.svarog.SvException;
import com.prtech.svarog.SvReader;
import com.prtech.svarog.SvWriter;
import com.prtech.svarog_common.DbDataObject;

public class AnimalIncomeDetails {

	static final Logger log4j = LogManager.getLogger(AnimalIncomeDetails.class.getName());
	public float average_weight;
	public float lcu_total;
	public float lcu_meat;
	public float lcu_milk;
	public float lcu_other;
	String note;

	public AnimalIncomeDetails() {
	}

	static DbDataObject setValues(DbDataObject obj, AnimalIncomeDetails details) {
		obj.setVal(VC.AVERAGE_WEIGHT, details.average_weight);
		obj.setVal(VC.LCU_TOTAL, details.lcu_total);
		obj.setVal(VC.LCU_MEAT, details.lcu_meat);
		obj.setVal(VC.LCU_MILK, details.lcu_milk);
		obj.setVal(VC.LCU_OTHER, details.lcu_other);
		obj.setVal(VC.NOTE, details.note);
		return obj;
	}

	static AnimalIncomeDetails setValue(AnimalIncomeDetails details, String field, Object value) {
		switch (field) {
		case VC.AVERAGE_WEIGHT:
			details.average_weight = Float.parseFloat(value.toString());
			break;
		case VC.LCU_TOTAL:
			details.lcu_total = Float.parseFloat(value.toString());
			break;
		case VC.LCU_MILK:
			details.lcu_milk = Float.parseFloat(value.toString());
			break;
		case VC.LCU_MEAT:
			details.lcu_meat = Float.parseFloat(value.toString());
			break;
		case VC.LCU_OTHER:
			details.lcu_other = Float.parseFloat(value.toString());
			break;
		case VC.NOTE:
			details.note = value.toString();
			break;
		default:
			break;
		}
		return details;
	}

	protected List<String> saveObject(Long objectId, Long parentId, AnimalIncomeDetails details, SvReader svr,
			SvWriter svw) throws SvException {
		DbDataObject dbo = null;
		List<String> errorsList = checkData(parentId, details, svr);
		if (errorsList.isEmpty()) {
			boolean edited = false;
			if (objectId == 0) {
				dbo = new DbDataObject();
				dbo.setObjectType(SvReader.getTypeIdByName(VC.ANIMAL_INCOME_DETAILS));
				dbo.setParentId(parentId);
			} else {
				dbo = DbReader.getObjectVersion(objectId, VC.ANIMAL_INCOME_DETAILS, true, svr);
				edited = isObjectEdited(dbo, details, svr);
			}

			if (objectId == 0 || edited) {
				dbo = setValues(dbo, details);
				svw.saveObject(dbo);
			}
		} else {
			log4j.trace("The following validation errors has appeared:");
			for (String error : errorsList)
				log4j.trace(error.toString());
		}
		return errorsList;
	}

	private List<String> checkData(Long parentId, AnimalIncomeDetails details, SvReader svr) throws SvException {
		List<String> errors = new ArrayList<String>(0);
		DbDataObject AssetType = svr.getObjectById(parentId, SvReader.getTypeIdByName(VC.ASSET_TYPE), null);

		if (!AssetType.getVal(VC.STD_INCOME_PER_UNIT).equals(details.lcu_total)) {
			errors.add("LCU Total value is not equal to Standard income per unit value of that Asset type.");
		}

		if (details.lcu_meat + details.lcu_milk + details.lcu_other != details.lcu_total) {
			errors.add("Entered values are not valid.");
		}

		return errors;
	}

	private boolean isObjectEdited(DbDataObject dbo, AnimalIncomeDetails details, SvReader svr) {
		boolean isEdited = false;

		if (dbo.getVal(VC.LCU_TOTAL).equals(details.lcu_total)) {
			isEdited = true;
		} else if (dbo.getVal(VC.LCU_MEAT).equals(details.lcu_meat)) {
			isEdited = true;
		} else if (dbo.getVal(VC.LCU_MILK).equals(details.lcu_milk)) {
			isEdited = true;
		} else if (dbo.getVal(VC.LCU_OTHER).equals(details.lcu_other)) {
			isEdited = true;
		}

		return isEdited;
	}

}
