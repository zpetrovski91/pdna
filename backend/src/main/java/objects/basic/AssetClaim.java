package objects.basic;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.google.gson.JsonObject;
import com.prtech.pdna.DbReader;
import com.prtech.pdna.VC;
import com.prtech.svarog.I18n;
import com.prtech.svarog.SvException;
import com.prtech.svarog.SvReader;
import com.prtech.svarog.SvWriter;
import com.prtech.svarog.svCONST;
import com.prtech.svarog_common.DbDataArray;
import com.prtech.svarog_common.DbDataObject;
import com.prtech.svarog_common.ResponseHandler;
import com.prtech.svarog_common.ResponseHandler.MessageType;

public class AssetClaim {

	static final Logger log4j = LogManager.getLogger(AssetClaim.class.getName());
	public String property_name;
	public long asset_type_id;
	public String asset_commodity;
	public String location;
	public long location_obj_id;
	public String cadastral_munic;
	public String cadastral_division;
	public String cadastral_parcel;
	public String unit;
	public float damaged_units;
	public float destroyed_units;
	public float c_damaged_units;
	public float c_destroyed_units;
	public float cld_id;
	public String note;
	public float latitude;
	public float longitude;
	public float units_before;

	public AssetClaim() {
	}

	static DbDataObject setAssetClaimValues(DbDataObject obj, AssetClaim assetClaim) {
		obj.setVal(VC.LOCATION, assetClaim.location);
		obj.setVal(VC.LOCATION_OBJ_ID, assetClaim.location_obj_id);
		obj.setVal(VC.CADASTRAL_MUNIC, assetClaim.cadastral_munic);
		obj.setVal(VC.CADASTRAL_DIVISION, assetClaim.cadastral_division);
		obj.setVal(VC.CADASTRAL_PARCEL, assetClaim.cadastral_parcel);
		obj.setVal(VC.PROPERTY_NAME, assetClaim.property_name);
		obj.setVal(VC.ASSET_TYPE_ID, assetClaim.asset_type_id);
		obj.setVal(VC.COMMODITY_OR_ASSET, assetClaim.asset_commodity);
		obj.setVal(VC.DAMAGED_UNITS, assetClaim.damaged_units);
		obj.setVal(VC.DESTROYED_UNITS, assetClaim.destroyed_units);
		obj.setVal(VC.C_DAMAGED_UNITS, assetClaim.damaged_units);
		obj.setVal(VC.C_DESTROYED_UNITS, assetClaim.destroyed_units);
		obj.setVal(VC.UNIT, assetClaim.unit);
		obj.setVal(VC.NOTE, assetClaim.note);
		obj.setVal(VC.UNITS_BEFORE, assetClaim.units_before);
		if (assetClaim.latitude != 0 && assetClaim.longitude != 0) {
			obj.setVal(VC.LATITUDE, assetClaim.latitude);
			obj.setVal(VC.LONGITUDE, assetClaim.longitude);
		}
		return obj;
	}

	public static AssetClaim setValue(AssetClaim assetClaim, String field, Object value) {
		switch (field) {
		case VC.PROPERTY_NAME:
			assetClaim.property_name = value.toString();
			break;
		case VC.ASSET_TYPE_ID:
			assetClaim.asset_type_id = Integer.parseInt(value.toString());
			break;
		case VC.COMMODITY_OR_ASSET:
			assetClaim.asset_commodity = value.toString();
			break;
		case VC.LOCATION:
			assetClaim.location = value.toString();
			break;
		case VC.LOCATION_OBJ_ID:
			assetClaim.location_obj_id = Long.parseLong(value.toString());
			break;
		case VC.CADASTRAL_MUNIC:
			assetClaim.cadastral_munic = value.toString();
			break;
		case VC.CADASTRAL_DIVISION:
			assetClaim.cadastral_division = value.toString();
			break;
		case VC.CADASTRAL_PARCEL:
			assetClaim.cadastral_parcel = value.toString();
			break;
		case VC.UNIT:
			assetClaim.unit = value.toString();
			break;
		case VC.DAMAGED_UNITS:
			assetClaim.damaged_units = Float.parseFloat(value.toString());
			break;
		case VC.DESTROYED_UNITS:
			assetClaim.destroyed_units = Float.parseFloat(value.toString());
			break;
		case VC.C_DAMAGED_UNITS:
			assetClaim.c_damaged_units = Float.parseFloat(value.toString());
			break;
		case VC.C_DESTROYED_UNITS:
			assetClaim.c_destroyed_units = Float.parseFloat(value.toString());
			break;
		case VC.NOTE:
			assetClaim.note = value.toString();
			break;
		case VC.CLD_ID:
			assetClaim.cld_id = Integer.parseInt(value.toString());
			break;
		case VC.LATITUDE:
			assetClaim.latitude = Float.parseFloat(value.toString());
			break;
		case VC.LONGITUDE:
			assetClaim.longitude = Float.parseFloat(value.toString());
			break;
		case VC.UNITS_BEFORE:
			assetClaim.units_before = Float.parseFloat(value.toString());
		default:
			break;
		}
		return assetClaim;
	}

	static Object getValue(AssetClaim assetClaim, String field) {
		Object o = null;
		switch (field) {
		case VC.PROPERTY_NAME:
			o = assetClaim.property_name;
			break;
		case VC.ASSET_TYPE_ID:
			o = assetClaim.asset_type_id;
			break;
		case VC.COMMODITY_OR_ASSET:
			o = assetClaim.asset_commodity;
			break;
		case VC.LOCATION:
			o = assetClaim.location;
			break;
		case VC.LOCATION_OBJ_ID:
			o = assetClaim.location_obj_id;
			break;
		case VC.CADASTRAL_MUNIC:
			o = assetClaim.cadastral_munic;
			break;
		case VC.CADASTRAL_DIVISION:
			o = assetClaim.cadastral_division;
			break;
		case VC.CADASTRAL_PARCEL:
			o = assetClaim.cadastral_parcel;
			break;
		case VC.UNIT:
			o = assetClaim.unit;
			break;
		case VC.DAMAGED_UNITS:
			o = assetClaim.damaged_units;
			break;
		case VC.DESTROYED_UNITS:
			o = assetClaim.destroyed_units;
			break;
		case VC.C_DAMAGED_UNITS:
			o = assetClaim.c_damaged_units;
			break;
		case VC.C_DESTROYED_UNITS:
			o = assetClaim.c_destroyed_units;
			break;
		case VC.NOTE:
			o = assetClaim.note;
			break;
		case VC.CLD_ID:
			o = assetClaim.cld_id;
			break;
		case VC.LATITUDE:
			o = assetClaim.latitude;
			break;
		case VC.LONGITUDE:
			o = assetClaim.longitude;
			break;
		case VC.UNITS_BEFORE:
			o = assetClaim.units_before;
		default:
			break;
		}
		return o;
	}

	public List<String> saveObject(long parentId, long objectId, AssetClaim ac, String locale, SvReader svr,
			SvWriter svw) throws SvException {
		DbDataObject dbo = null;
		List<String> errorsList = new ArrayList<>();
		errorsList = checkValidAssetClaimData(ac, locale, svr);
		if (errorsList.isEmpty()) {
			String locationFullName = new DbReader().findLocationFullName(ac.location_obj_id, svr);
			if (locationFullName.equals(VC.EMPTY_STRING)) {
				// case when location_obj_id is id of codelist data
				setLocationFields(ac, svr);
			} else {
				ac.location = locationFullName;
			}
			if (objectId == 0) {
				dbo = new DbDataObject();
				dbo.setObjectType(SvReader.getTypeIdByName(VC.ASSET_CLAIM));
				dbo.setParentId(parentId);
				ac.asset_commodity = findAssetName(ac.asset_type_id, svr);
			} else {
				dbo = DbReader.getObjectVersion(objectId, VC.ASSET_CLAIM, true, svr);
			}
			ac.unit = setUnit(ac.asset_type_id, svr);
			dbo = setAssetClaimValues(dbo, ac);
			svw.saveObject(dbo);
		}
		if (!errorsList.isEmpty()) {
			log4j.trace("The following validation errors has appeared:");
			for (String error : errorsList)
				log4j.trace(error.toString());
		}
		return errorsList;
	}

	private String findAssetName(long asset_type_id, SvReader svr) throws SvException {
		String assetName = VC.EMPTY_STRING;
		DbDataObject at = svr.getObjectById(asset_type_id, SvReader.getTypeIdByName(VC.ASSET_TYPE), null);
		if (!Objects.isNull(at)) {
			assetName = at.getVal(VC.ASSET_NAME).toString();
		}
		return assetName;
	}

	private String setUnit(long asset_type_id, SvReader svr) throws SvException {
		String unitCode = VC.EMPTY_STRING;
		DbDataObject at = null;
		at = svr.getObjectById(asset_type_id, SvReader.getTypeIdByName(VC.ASSET_TYPE), null);
		if (!Objects.isNull(at)) {
			unitCode = at.getVal(VC.UNIT).toString();
		}
		return unitCode;
	}

	private void setLocationFields(AssetClaim assetClaim, SvReader svr) throws SvException {
		DbReader dbr = new DbReader();
		Long locationObjId = 0L;
		String fieldName = VC.EMPTY_STRING;
		String locationFullName = VC.EMPTY_STRING;
		String level = VC.EMPTY_STRING;
		DbDataObject locationCodes = svr.getObjectById(assetClaim.location_obj_id, svCONST.OBJECT_TYPE_CODE, null);
		if (!Objects.isNull(locationCodes)) {
			String parent_code_value = locationCodes.getVal(VC.PARENT_CODE_VALUE).toString();

			switch (parent_code_value) {
			case VC.STATE:
				level = VC.codeValue_1;
				fieldName = VC.LEVEL_1;
				break;
			case VC.REGION:
				level = VC.codeValue_2;
				fieldName = VC.LEVEL_2;
				break;
			case VC.MUNICIPALITY:
				level = VC.codeValue_3;
				fieldName = VC.LEVEL_3;
				break;
			case VC.COMMUNITY:
				level = VC.codeValue_4;
				fieldName = VC.LEVEL_4;
				break;
			default:
				break;
			}
			locationObjId = dbr.findLocationObject(fieldName, locationCodes.getVal(VC.CODE_VALUE).toString(), level,
					svr);
			locationFullName = dbr.findLocationFullName(locationObjId, svr);
		}

		assetClaim.location_obj_id = locationObjId;
		assetClaim.location = locationFullName;
	}

	public List<String> checkValidAssetClaimData(AssetClaim assetClaim, String locale, SvReader svr) {
		List<String> errors = new ArrayList<String>(0);
		if (assetClaim.units_before < assetClaim.damaged_units + assetClaim.destroyed_units) {
			errors.add(I18n.getText(locale, VC.dala_error_units_before_smaller_than_units));
		}
		if (AssetClaim.getValue(assetClaim, VC.ASSET_TYPE_ID).equals(0L)) {
			errors.add(I18n.getText(locale, VC.dala_error_invalid_asset_type));
		}
		if (AssetClaim.getValue(assetClaim, VC.COMMODITY_OR_ASSET) == null) {
			errors.add(I18n.getText(locale, VC.dala_error_mandatory_commodity));
		}
		if ((assetClaim.damaged_units < 0) || (assetClaim.destroyed_units < 0)) {
	        errors.add(I18n.getText(locale, VC.dala_error_negative_value));
        }
		return errors;
	}

	/**
	 * Method that invalidates ASSET_CLAIM and its dependent objects
	 * 
	 * @param objectId
	 * @param jrh
	 * @param dbr
	 * @param svr
	 * @param svw
	 * @throws SvException
	 */
	public ResponseHandler invalidateAssetClaim(Long objectId, ResponseHandler jrh, DbReader dbr, SvReader svr,
			SvWriter svw) throws SvException {
		DbDataObject assetClaim = svr.getObjectById(objectId, SvReader.getTypeIdByName(VC.ASSET_CLAIM), null);
		DbDataArray assetClaimArr = new DbDataArray();
		if (assetClaim == null) {
			jrh.create(MessageType.ERROR, I18n.getText(VC.dala_no_asset_claim_found),
					I18n.getText(VC.dala_no_asset_claim_found), new JsonObject());
			throw new SvException(VC.dala_no_asset_claim_found, svr.getInstanceUser());
		}
		DbDataArray cldBasic = svr.getObjectsByParentId(objectId, SvReader.getTypeIdByName(VC.CLD_BASIC), null);
		if (cldBasic != null && !cldBasic.isEmpty()) {
			svw.deleteObjects(cldBasic, true, true);
		}
		DbDataArray dal = dbr.searchDbObjectsBySingleFilter(SvReader.getTypeIdByName(VC.DAL), VC.ASSET_CLAIM_ID,
				objectId, svr);
		if (dal != null && !dal.isEmpty()) {
			svw.deleteObjects(dal, true, true);
		}
		assetClaimArr.addDataItem(assetClaim);
		svw.deleteObjects(assetClaimArr, true, true);
		svw.dbCommit();
		jrh.create(MessageType.SUCCESS, I18n.getText(VC.dala_success_invalidate_asset_claim),
				I18n.getText(VC.dala_success_invalidate_asset_claim), new JsonObject());
		return jrh;
	}
}