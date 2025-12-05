package com.prtech.pdna;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.prtech.svarog.SvException;
import com.prtech.svarog.SvReader;
import com.prtech.svarog_common.DbDataArray;
import com.prtech.svarog_common.DbDataObject;

public class Validations {

	static final Logger log4j = LogManager.getLogger(Validations.class.getName());

	/**
	 * Method for fetching permissions per object of type User or UserGroup
	 * 
	 * @param aclConfigUnq
	 * @param dbo
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public boolean checkIfDboUserOrUserGroupHasPermission(String labelCode, DbDataObject dbo, SvReader svr)
			throws SvException {
		boolean result = false;
		DbDataArray dbArrAclsPerUserOrUserGroupGroup = svr.getPermissions(dbo, svr);
		if (!dbArrAclsPerUserOrUserGroupGroup.getItems().isEmpty()) {
			for (DbDataObject dboAcl : dbArrAclsPerUserOrUserGroupGroup.getItems()) {
				if (labelCode.equals(dboAcl.getVal(VC.LABEL_CODE))) {
					result = true;
					break;
				}
			}
		}
		return result;
	}

	public static boolean checkIfDbDataArrayContainsPermission(DbDataArray dbArrayPermissions, String permission) {
		boolean result = false;
		for (DbDataObject dbo : dbArrayPermissions.getItems()) {
			if (dbo.getVal(VC.LABEL_CODE).equals(permission)) {
				result = true;
				break;
			}
		}
		return result;
	}

	public static boolean dboUserGroupHasPermission(DbDataObject dboUserGroup, String permissionCode, SvReader svr)
			throws SvException {
		DbReader reader = new DbReader();
		DbDataObject dboAcl = reader.getPermissionPerUserOrUserGroup(dboUserGroup, permissionCode, svr);
		if (dboAcl == null)
			return false;
		else
			return true;
	}

	/**
	 * Method that checks if a disaster claim's location is subordinate of the
	 * associated disaster's location
	 * 
	 * @param disasterClaimObj
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public Boolean checkIfClaimLocationIsSubordineOfDisasterLocation(DbDataObject disasterClaimObj, SvReader svr)
			throws SvException {
		// fetch the claim location
		Long disasterClaimLocationObjId = Long.valueOf(disasterClaimObj.getVal(VC.LOCATION_OBJ_ID).toString());
		DbDataObject disasterClaimlocationObj = svr.getObjectById(disasterClaimLocationObjId,
				SvReader.getTypeIdByName(VC.LOCATION), null);
		// fetch the disaster location
		Long disasterObjId = Long.valueOf(disasterClaimObj.getVal(VC.DISASTER_ID).toString());
		DbDataObject disasterObj = svr.getObjectById(disasterObjId, SvReader.getTypeIdByName(VC.DISASTER), null);
		Long disasterLocationObjId = Long.valueOf(disasterObj.getVal(VC.LOCATION_OBJ_ID).toString());
		DbDataObject disasterLocationObj = svr.getObjectById(disasterLocationObjId,
				SvReader.getTypeIdByName(VC.LOCATION), null);
		if (disasterLocationObj != null) {
			// fetch the disaster location level
			String disasterLocationLevel = disasterLocationObj.getVal(VC.LEVEL).toString();
			// do the compare
			if (disasterLocationObj.equals(disasterClaimlocationObj)) {
				return true;
			}
			switch (disasterLocationLevel) {
			case VC.codeValue_1:
				if (compareLocationLevel(VC.codeValue_1, disasterLocationObj, disasterClaimlocationObj))
					return true;
				break;
			case VC.codeValue_2:
				if (compareLocationLevel(VC.codeValue_1, disasterLocationObj, disasterClaimlocationObj)
						&& (compareLocationLevel(VC.codeValue_2, disasterLocationObj, disasterClaimlocationObj)))
					return true;
				break;
			case VC.codeValue_3:
				if (compareLocationLevel(VC.codeValue_1, disasterLocationObj, disasterClaimlocationObj)
						&& compareLocationLevel(VC.codeValue_2, disasterLocationObj, disasterClaimlocationObj)
						&& compareLocationLevel(VC.codeValue_3, disasterLocationObj, disasterClaimlocationObj))
					return true;
				break;
			case VC.codeValue_4:
				if (compareLocationLevel(VC.codeValue_1, disasterLocationObj, disasterClaimlocationObj)
						&& compareLocationLevel(VC.codeValue_2, disasterLocationObj, disasterClaimlocationObj)
						&& compareLocationLevel(VC.codeValue_3, disasterLocationObj, disasterClaimlocationObj)
						&& compareLocationLevel(VC.codeValue_4, disasterLocationObj, disasterClaimlocationObj))
					return true;
				break;
			}
		}
		return false;
	}

	public Boolean compareLocationLevel(String level, DbDataObject loc1, DbDataObject loc2) {
		Boolean result = false;
		String columnName = "";
		switch (level) {
		case "1":
			columnName = VC.LEVEL_1;
			break;
		case "2":
			columnName = VC.LEVEL_2;
			break;
		case "3":
			columnName = VC.LEVEL_3;
			break;
		case "4":
			columnName = VC.LEVEL_4;
			break;
		case "5":
			columnName = VC.LEVEL_5;
			break;
		default:
			break;
		}
		if (loc1.getVal(columnName).equals(loc2.getVal(columnName))) {
			result = true;
		}
		return result;
	}

	/**
	 * Method that checks if the fields should be shown in the JSON schema
	 * 
	 * @param fieldName
	 * @param assetClaim
	 * @param secondTableName
	 * @param assetTypeCategory
	 * @return
	 */
	public boolean checkValsForFields(String fieldName, DbDataObject assetClaim, String secondTableName,
			DbDataObject assetType) {
		String damagedUnitsForAssetClaim = VC.EMPTY_STRING;
		String destroyedUnitsForAssetClaim = VC.EMPTY_STRING;
		String condition = VC.EMPTY_STRING;
		if (assetClaim.getVal(VC.DAMAGED_UNITS) != null) {
			damagedUnitsForAssetClaim = assetClaim.getVal(VC.DAMAGED_UNITS).toString();
		}
		if (assetClaim.getVal(VC.DESTROYED_UNITS) != null) {
			destroyedUnitsForAssetClaim = assetClaim.getVal(VC.DESTROYED_UNITS).toString();
		}
		switch (fieldName) {
		case VC.RETURN_REVENUE:
			condition = destroyedUnitsForAssetClaim;
			if (condition.equals(VC.EMPTY_STRING) || condition.equals("0.00")) {
				return false;
			}
			break;
		case VC.YIELD_REDUCTION:
			if (!secondTableName.equals(VC.CLD_FISHERY) && (damagedUnitsForAssetClaim.equals(VC.EMPTY_STRING)
					|| damagedUnitsForAssetClaim.equals("0.00"))) {
				return false;
			}
			break;
		case VC.RECOVERY_COST:
		case VC.C_DAMAGED_UNITS:
		case VC.YRS_UNTIL_RECOVER:
		case VC.REPAIR_COST:
			if (damagedUnitsForAssetClaim.equals(VC.EMPTY_STRING) || damagedUnitsForAssetClaim.equals("0.00")) {
				return false;
			}
			break;
		case VC.REPLACEMENT_COST:
		case VC.C_DESTROYED_UNITS:
		case VC.IS_REPLANT_POSSIBLE:
		case VC.YRS_UNTIL_PRODUCTIVE:
			// case VC.BROODSTOCK_UNITS_LOST:
			if (destroyedUnitsForAssetClaim.equals(VC.EMPTY_STRING) || destroyedUnitsForAssetClaim.equals("0.00")) {
				return false;
			}
			break;
		}
		return true;
	}
}
