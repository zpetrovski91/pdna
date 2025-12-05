package objects.basic;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.prtech.pdna.DbReader;
import com.prtech.pdna.VC;
import com.prtech.svarog.I18n;
import com.prtech.svarog.SvException;
import com.prtech.svarog.SvReader;
import com.prtech.svarog.SvWriter;
import com.prtech.svarog_common.DbDataObject;

public class AssetType {

	static final Logger log4j = LogManager.getLogger(AssetType.class.getName());
	public String subsector;
	public String category;
	public String additional;
	public String type;
	public String name;
	public String asset_name;
	public String unit;
	public String currency;
	public float replacement_unit_cost;
	public float std_income_per_unit;
	public float expected_yield;
	public float estimated_price;
	public float standard_recovery;
	public float catch_per_day;
	public String time_unit;
	public String commercial_type;
	String note;

	public AssetType() {
	}

	static DbDataObject setValues(DbDataObject obj, AssetType assetType) {
		obj.setVal(VC.SUBSECTOR, assetType.subsector);
		obj.setVal(VC.CATEGORY, assetType.category);
		obj.setVal(VC.ADDITIONAL, assetType.additional);
		obj.setVal(VC.TYPE, assetType.type);
		obj.setVal(VC.NAME, assetType.name.substring(0, 1).toUpperCase() + assetType.name.substring(1).toLowerCase());
		obj.setVal(VC.ASSET_NAME, assetType.asset_name);
		obj.setVal(VC.UNIT, assetType.unit);
		obj.setVal(VC.REPLACEMENT_COST_UNIT, assetType.replacement_unit_cost);
		obj.setVal(VC.CURRENCY, assetType.currency);
		obj.setVal(VC.STD_INCOME_PER_UNIT, assetType.std_income_per_unit);
		obj.setVal(VC.EXPECTED_YIELD, assetType.expected_yield);
		obj.setVal(VC.ESTIMATED_PRICE, assetType.estimated_price);
		obj.setVal(VC.STANDARD_RECOVERY, assetType.standard_recovery);
		obj.setVal(VC.CATCH_PER_DAY, assetType.catch_per_day);
		obj.setVal(VC.TIME_UNIT, assetType.time_unit);
		obj.setVal(VC.NOTE, assetType.note);
		return obj;
	}

	public static AssetType setValue(AssetType assetType, String field, Object value) {
		switch (field) {
		case VC.SUBSECTOR:
			assetType.subsector = value.toString();
			break;
		case VC.CATEGORY:
			assetType.category = value.toString();
			break;
		case VC.ADDITIONAL:
			assetType.additional = value.toString();
			break;
		case VC.TYPE:
			assetType.type = value.toString();
			break;
		case VC.NAME:
			assetType.name = value.toString();
			assetType.name = assetType.name.substring(0, 1).toUpperCase() + assetType.name.substring(1).toLowerCase();
			break;
		case VC.ASSET_NAME:
			assetType.asset_name = value.toString();
			break;
		case VC.UNIT:
			assetType.unit = value.toString();
			break;
		case VC.CURRENCY:
			assetType.currency = value.toString();
			break;
		case VC.REPLACEMENT_COST_UNIT:
			assetType.replacement_unit_cost = Float.parseFloat(value.toString());
			break;
		case VC.STD_INCOME_PER_UNIT:
			assetType.std_income_per_unit = Float.parseFloat(value.toString());
			break;
		case VC.EXPECTED_YIELD:
			assetType.expected_yield = Float.parseFloat(value.toString());
			break;
		case VC.ESTIMATED_PRICE:
			assetType.estimated_price = Float.parseFloat(value.toString());
			break;
		case VC.STANDARD_RECOVERY:
			assetType.standard_recovery = Float.parseFloat(value.toString());
			break;
		case VC.CATCH_PER_DAY:
			assetType.catch_per_day = Float.parseFloat(value.toString());
			break;
		case VC.TIME_UNIT:
			assetType.time_unit = value.toString();
			break;
		case VC.NOTE:
			assetType.note = value.toString();
			break;
		default:
			break;
		}
		return assetType;
	}

	static Object getValue(AssetType assetType, String field) {
		Object o = null;
		switch (field) {
		case VC.SUBSECTOR:
			o = assetType.subsector;
			break;
		case VC.CATEGORY:
			o = assetType.category;
			break;
		case VC.ADDITIONAL:
			o = assetType.additional;
			break;
		case VC.TYPE:
			o = assetType.type;
			break;
		case VC.NAME:
			o = assetType.name;
			break;
		case VC.ASSET_NAME:
			o = assetType.asset_name;
			break;
		case VC.UNIT:
			o = assetType.unit;
			break;
		case VC.CURRENCY:
			o = assetType.currency;
			break;
		case VC.REPLACEMENT_COST_UNIT:
			o = assetType.replacement_unit_cost;
			break;
		case VC.STD_INCOME_PER_UNIT:
			o = assetType.std_income_per_unit;
			break;
		case VC.EXPECTED_YIELD:
			o = assetType.expected_yield;
			break;
		case VC.ESTIMATED_PRICE:
			o = assetType.estimated_price;
			break;
		case VC.STANDARD_RECOVERY:
			o = assetType.standard_recovery;
			break;
		case VC.CATCH_PER_DAY:
			o = assetType.catch_per_day;
			break;
		case VC.TIME_UNIT:
			o = assetType.time_unit;
			break;
		case VC.NOTE:
			o = assetType.note;
			break;
		default:
			break;
		}
		return o;
	}

	/**
	 * Set disabled field to NULL
	 * 
	 * @param assetType
	 */
	public void setNullableFields(DbDataObject assetType) {
		if (assetType.getVal(VC.CATEGORY).toString().matches(VC.codeValue_22 + VC.PIPE_REGEX + VC.codeValue_32)) {
			assetType.setVal(VC.STANDARD_RECOVERY, null);
			assetType.setVal(VC.STD_INCOME_PER_UNIT, null);
		}
	}

	public List<String> saveObject(Long objectId, AssetType assetType, String locale, SvReader svr, SvWriter svw)
			throws SvException {
		assetType.asset_name = generateAssetTypeName(assetType, svr);
		List<String> errorsList = checkValidData(objectId, assetType, true, locale, svr);
		if (errorsList.isEmpty()) {
			DbDataObject dbo = null;
			if (objectId == 0) {
				dbo = new DbDataObject();
				dbo.setObjectType(SvReader.getTypeIdByName(VC.ASSET_TYPE));
			} else {
				dbo = DbReader.getObjectVersion(objectId, VC.ASSET_TYPE, true, svr);
			}
			dbo = setValues(dbo, assetType);
			setNullableFields(dbo);
			svw.saveObject(dbo);
		} else {
			log4j.trace("The following validation errors has appeared:");
			for (String error : errorsList)
				log4j.trace(error.toString());
		}
		return errorsList;
	}

	public List<String> checkValidData(Long objectId, AssetType assetTypeObject, Boolean checkNotNullConstraints,
			String locale, SvReader svr) throws SvException {
		List<String> errors = new ArrayList<String>(0);
		if (checkNotNullConstraints) {
			ArrayList<String> mandatoryFields = new ArrayList<String>();
			mandatoryFields.add(VC.SUBSECTOR);
			mandatoryFields.add(VC.CATEGORY);
			mandatoryFields.add(VC.NAME);
			mandatoryFields.add(VC.UNIT);
			mandatoryFields.add(VC.CURRENCY);
			for (String tempMandatoryField : mandatoryFields) {
				DbDataObject dboField = SvReader.getFieldByName(VC.ASSET_TYPE, tempMandatoryField);
				if (AssetType.getValue(assetTypeObject, tempMandatoryField) == null)
					errors.add(I18n.getText(locale, dboField.getAsString(VC.LABEL_CODE)) + " "
							+ I18n.getText(locale, VC.dala_error_mandatory_field));
			}
		}
		if (errors.isEmpty()) {
			if (objectId.equals(0L)) {
				if (!DbReader.checkUniqueData(VC.ASSET_TYPE, VC.ASSET_NAME, assetTypeObject.asset_name, svr)) {
					errors.add(I18n.getText(locale, VC.dala_error_object_already_exists));
				}
			} else {
				// edit Asset Type
				DbDataObject dbo = DbReader.getObjectVersion(objectId, VC.ASSET_TYPE, true, svr);
				if (!dbo.getVal(VC.ASSET_NAME).toString().equals(assetTypeObject.asset_name)) {
					if (!DbReader.checkUniqueData(VC.ASSET_TYPE, VC.ASSET_NAME, assetTypeObject.asset_name, svr)) {
						errors.add(I18n.getText(locale, VC.dala_error_object_already_exists));
					}
				}
			}
			if (assetTypeObject.category.matches(VC.codeValue_11 + VC.PIPE_REGEX + VC.codeValue_12)
					&& !Objects.isNull(assetTypeObject.std_income_per_unit)
					&& !Objects.isNull(assetTypeObject.expected_yield)
					&& !Objects.isNull(assetTypeObject.estimated_price)) {
				assetTypeObject.std_income_per_unit = assetTypeObject.expected_yield * assetTypeObject.estimated_price;
			}
		}
		return errors;
	}

	/**
	 * Method that generates the name for the ASSET_TYPE
	 * 
	 * @param assetType
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	private String generateAssetTypeName(AssetType assetType, SvReader svr) throws SvException {
		String name = assetType.name;
		String type = VC.EMPTY_STRING;
		String category = VC.EMPTY_STRING;
		DbReader dbr = new DbReader();
		if (assetType.subsector.equals(VC.codeValue_6)) {
			type = "item";
		} else {
			type = dbr.findLabelNameByCode(assetType.type, VC.ASSET_TYPE_TYPE, svr);
		}
		category = dbr.findLabelNameByCode(assetType.category, VC.SUBSECTOR_CATEGORY, svr);
		return category + "; " + type + ", " + name;
	}

}