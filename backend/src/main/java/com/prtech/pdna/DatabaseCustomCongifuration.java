package com.prtech.pdna;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.logging.log4j.Logger;

import com.prtech.svarog.SvConf;
import com.prtech.svarog.SvException;
import com.prtech.svarog.SvReader;
import com.prtech.svarog.SvSecurity;
import com.prtech.svarog.SvWriter;
import com.prtech.svarog.svCONST;
import com.prtech.svarog_common.DbDataArray;
import com.prtech.svarog_common.DbDataObject;
import com.prtech.svarog_common.DbSearchCriterion;
import com.prtech.svarog_common.DbSearchCriterion.DbCompareOperand;
import com.prtech.svarog_common.DbSearchExpression;

/**
 * Class that contains all DB Custom configurations
 * 
 *
 */
public class DatabaseCustomCongifuration {

	public final Logger log4j = SvConf.getLogger(DatabaseCustomCongifuration.class);

	// static vars for user group permissions
	public String disasterRegPermissions = VC.USERS + VC.COMMA + VC.DISASTER_REG
			+ ":card.dala_access,card.spatial_access,ENTITY.READ,DISASTER.FULL,DISASTER_CLAIM.FULL,DAL.READ,LOCATION.FULL,DL_INDICATORS.FULL";
	public String itemRegPermissions = VC.USERS + VC.COMMA + VC.ITEM_REG
			+ ":card.dala_access,card.spatial_access,ASSET_TYPE.FULL,UNIT_TYPE_CONV.FULL,DAL_CROPS.FULL,DAL_LIVESTOCK.FULL,DAL_FORESTRY.FULL,DAL_FISHERIES.FULL,DAL_AQUACULTURE.FULL,CURRENCY.FULL";
	public String entityRegPermissions = VC.USERS + VC.COMMA + VC.ENTITY_REG
			+ ":card.dala_access,card.spatial_access,ENTITY.FULL,DISASTER_CLAIM.READ,LOCATION.FULL";
	public String disasterCaseRegPermissions = VC.USERS + VC.COMMA + VC.DISASTER_CASE_REG
			+ ":card.dala_access,card.spatial_access,ENTITY.READ,DISASTER.READ,DISASTER_CLAIM.FULL,ASSET_TYPE.READ,ASSET_CLAIM.FULL,DAL.READ,DAL_CROPS.FULL,DAL_LIVESTOCK.FULL,DAL_FORESTRY.FULL,DAL_FISHERIES.FULL,DAL_AQUACULTURE.FULL,LOCATION.FULL,CLD_BASIC.READ,CLAIM_CALCULATION.FULL";
	public String valuatorsPermissions = VC.USERS + VC.COMMA + VC.VALUATORS
			+ ":card.dala_access,card.spatial_access,ENTITY.READ,DISASTER.READ,DISASTER_CLAIM.FULL,ASSET_TYPE.READ,ASSET_CLAIM.READ,DAL.FULL,DAL_CROPS.FULL,DAL_LIVESTOCK.FULL,DAL_FORESTRY.FULL,DAL_FISHERIES.FULL,DAL_AQUACULTURE.FULL,LOCATION.FULL,CLD_BASIC.FULL,CLAIM_CALCULATION.FULL,CLD_CROPS_ANNUAL.FULL,CLD_CROPS_PERENNIAL.FULL,CLD_LIVESTOCK.FULL,CLD_FISHERY.FULL,CLD_AQUACULTURE.FULL,CLD_FORESTRY.FULL,CLD_ITEMS.FULL,DL_CUMULATIVE.FULL";
	public String pdnaAdministratorsPermissions = VC.ADMINISTRATORS + VC.COMMA + VC.PDNA_ADMINISTRATORS
			+ ":card.dala_access,card.spatial_access,custom.remove_disaster_claim,custom.remove_asset_claim,custom.remove_disaster,custom.remove_entity,custom.remove_item,ENTITY.FULL,ASSET_TYPE.FULL,ASSET_CLAIM.FULL,CLD_BASIC.FULL,CLD_CROPS_ANNUAL.FULL,CLD_CROPS_PERENNIAL.FULL,CLD_LIVESTOCK.FULL,CLD_FISHERY.FULL,CLD_AQUACULTURE.FULL,"
			+ "CLD_FORESTRY.FULL,CLD_ITEMS.FULL,CLAIM_CALCULATION.FULL,UNIT_TYPE_CONV.FULL,DISASTER_CLAIM.FULL,DISASTER.FULL,DISASTER_TYPE.FULL,LOCATION.FULL,ANIMAL_INCOME_DETAILS.FULL,DAL.FULL,DAL_CROPS.FULL,"
			+ "DAL_LIVESTOCK.FULL,DAL_FORESTRY.FULL,DAL_FISHERIES.FULL,DAL_AQUACULTURE.FULL,CURRENCY.FULL,DL_INDICATORS.FULL,DL_CUMULATIVE.FULL";
	public String reportsPermissions = VC.USERS + VC.COMMA + VC.REPORTS
			+ ":card.dala_access,card.spatial_access,ASSET_CLAIM.READ,DAL.READ,DAL_CROPS.READ,DAL_LIVESTOCK.READ,DAL_FORESTRY.READ,DAL_FISHERIES.READ,DAL_AQUACULTURE.READ,DL_INDICATORS.READ";
	
	public static List<String> protectedUsers = Arrays.asList(VC.ADMIN, VC.T_DISASTER_REG, VC.T_ITEM_REG,
			VC.T_ENTITY_REG, VC.T_DISASTER_CASE_REG, VC.T_REPORTS, VC.T_ADMIN, VC.T_VALUATOR);
	/**
	 * Method that creates a batch of users and groups with links between them
	 * 
	 * @param dbw
	 * @param svr
	 * @param svw
	 * @return
	 * @throws SvException
	 */
	public DbDataArray createUsersAndGroups(DbWriter dbw, SvReader svr, SvWriter svw) throws SvException {
		DbDataArray usersAndGroups = new DbDataArray();
		DbDataArray usersAndGroupsForSave = new DbDataArray();
		DbDataArray linksUserAndGroups = new DbDataArray();
		UserManager um = new UserManager();
		DbDataObject dboUserGroup1 = um.createUserGroupIfNotExist(VC.ADMINISTRATORS, VC.ADMINISTRATORS, VC.FULL,
				"admin@admin.com", svr);
		usersAndGroups.addDataItem(dboUserGroup1);
		DbDataObject dboUserGroup2 = um.createUserGroupIfNotExist(VC.USERS, VC.USERS, VC.POA, "user@user.com", svr);
		usersAndGroups.addDataItem(dboUserGroup2);
		DbDataObject dboUserGroup3 = um.createUserGroupIfNotExist(VC.USERS, VC.DISASTER_REG, VC.POA,
				"disaster_reg@dala.com", svr);
		usersAndGroups.addDataItem(dboUserGroup3);
		DbDataObject dboUserGroup4 = um.createUserGroupIfNotExist(VC.USERS, VC.ITEM_REG, VC.POA, "items_reg@dala.com",
				svr);
		usersAndGroups.addDataItem(dboUserGroup4);
		DbDataObject dboUserGroup5 = um.createUserGroupIfNotExist(VC.USERS, VC.ENTITY_REG, VC.POA,
				"entity_reg@dala.com", svr);
		usersAndGroups.addDataItem(dboUserGroup5);
		DbDataObject dboUserGroup6 = um.createUserGroupIfNotExist(VC.USERS, VC.DISASTER_CASE_REG, VC.POA,
				"disaster_case_reg@dala.com", svr);
		usersAndGroups.addDataItem(dboUserGroup6);
		DbDataObject dboUserGroup7 = um.createUserGroupIfNotExist(VC.USERS, VC.REPORTS, VC.POA, "reports@dala.com",
				svr);
		usersAndGroups.addDataItem(dboUserGroup7);
		DbDataObject dboUserGroup8 = um.createUserGroupIfNotExist(VC.ADMINISTRATORS, VC.PDNA_ADMINISTRATORS, VC.FULL,
				"t.admin@dala.com", svr);
		usersAndGroups.addDataItem(dboUserGroup8);
		DbDataObject dboUserGroup9 = um.createUserGroupIfNotExist(VC.USERS, VC.VALUATORS, VC.POA, "valuators@dala.com",
				svr);
		usersAndGroups.addDataItem(dboUserGroup9);
		DbDataObject user1 = um.createUserIfNotExist("123", VC.ADMIN, "admin@admin.com", "welcome", "ADMIN", "ADMIN",
				dbw, svr);
		usersAndGroups.addDataItem(user1);
		DbDataObject user2 = um.createUserIfNotExist("123", VC.T_DISASTER_REG, "disaster@test.com", "pdna2024", "TEST",
				"DISASTER", dbw, svr);
		usersAndGroups.addDataItem(user2);
		DbDataObject user3 = um.createUserIfNotExist("123", VC.T_ITEM_REG, "item@test.com", "pdna2024", "TEST", "ITEM",
				dbw, svr);
		usersAndGroups.addDataItem(user3);
		DbDataObject user4 = um.createUserIfNotExist("123", VC.T_ENTITY_REG, "entity@test.com", "pdna2024", "TEST",
				"ENTITY", dbw, svr);
		usersAndGroups.addDataItem(user4);
		DbDataObject user5 = um.createUserIfNotExist("123", VC.T_DISASTER_CASE_REG, "disaster_case@test.com",
				"pdna2024", "TEST", "DISASTER_CASE", dbw, svr);
		usersAndGroups.addDataItem(user5);
		DbDataObject user6 = um.createUserIfNotExist("123", VC.T_REPORTS, "reports@test.com", "pdna2024", "TEST",
				"REPORTS", dbw, svr);
		usersAndGroups.addDataItem(user6);
		DbDataObject user7 = um.createUserIfNotExist("123", VC.T_ADMIN, "t.admin@test.com", "welcome13", "T.ADMIN",
				"T.ADMIN", dbw, svr);
		usersAndGroups.addDataItem(user7);
		DbDataObject user8 = um.createUserIfNotExist("123", VC.T_VALUATOR, "t.valuator@test.com", "welcome13",
				"T.VALUATOR", "T.VALUATOR", dbw, svr);
		usersAndGroups.addDataItem(user8);
		for (DbDataObject tempDbo : usersAndGroups.getItems()) {
			if (tempDbo.getObjectId() == 0L) {
				usersAndGroupsForSave.addDataItem(tempDbo);
			}
		}
		if (!usersAndGroupsForSave.isEmpty()) {
			svw.saveObject(usersAndGroupsForSave);
			svw.dbCommit();
		}
		um.createLinksBetweenUsersAndUserGroups(user1, dboUserGroup1, dboUserGroup1, linksUserAndGroups, dbw, svr);
		um.createLinksBetweenUsersAndUserGroups(user2, dboUserGroup2, dboUserGroup3, linksUserAndGroups, dbw, svr);
		um.createLinksBetweenUsersAndUserGroups(user3, dboUserGroup2, dboUserGroup4, linksUserAndGroups, dbw, svr);
		um.createLinksBetweenUsersAndUserGroups(user4, dboUserGroup2, dboUserGroup5, linksUserAndGroups, dbw, svr);
		um.createLinksBetweenUsersAndUserGroups(user5, dboUserGroup2, dboUserGroup6, linksUserAndGroups, dbw, svr);
		um.createLinksBetweenUsersAndUserGroups(user6, dboUserGroup2, dboUserGroup7, linksUserAndGroups, dbw, svr);
		um.createLinksBetweenUsersAndUserGroups(user7, dboUserGroup8, dboUserGroup8, linksUserAndGroups, dbw, svr);
		um.createLinksBetweenUsersAndUserGroups(user8, dboUserGroup2, dboUserGroup9, linksUserAndGroups, dbw, svr);
		if (!linksUserAndGroups.isEmpty()) {
			svw.saveObject(linksUserAndGroups);
			svw.dbCommit();
		}
		return usersAndGroups;
	}

	/**
	 * Method that fetches svarog core table permissions
	 * 
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public ArrayList<String> getSvarogCoreTablePermission(SvReader svr) throws SvException {
		ArrayList<String> corePermissions = new ArrayList<String>();
		DbSearchCriterion cr11 = new DbSearchCriterion(VC.SYSTEM_TABLE, DbCompareOperand.EQUAL, true);
		DbDataArray dbArray1 = svr.getObjects(new DbSearchExpression().addDbSearchItem(cr11), svCONST.OBJECT_TYPE_TABLE,
				null, 0, 0);
		for (DbDataObject tempDbo : dbArray1.getItems()) {
			corePermissions.add(tempDbo.getVal(VC.TABLE_NAME) + ".FULL");
		}
		return corePermissions;
	}

	/**
	 * * Method that sets a permission to a given user group.
	 * 
	 * @param shouldCommit
	 * @param sidName
	 * @param sidType
	 * @param permissionKeys
	 * @param operation
	 * @param svr
	 * @param svs
	 * @return
	 */
	public boolean setSidPermission(Boolean shouldCommit, String sidName, Long sidType,
			ArrayList<String> permissionKeys, String operation, SvReader svr, SvSecurity svs) {
		DbDataObject sid = null;
		try {
			svs.setAutoCommit(false);
			sid = svs.getSid(sidName, sidType);
			for (String permissionKey : permissionKeys) {
				log4j.info(permissionKey.trim());
				if (operation.equals(VC.GRANT))
					svs.grantPermission(sid, permissionKey.trim());
				else if (operation.equals(VC.REVOKE))
					svs.revokePermission(sid, permissionKey.trim());
				else
					log4j.info("Operation must be either GRANT or REVOKE, Wrong operation:" + operation);
			}
			if (shouldCommit) {
				svs.dbCommit();
			}

		} catch (SvException e) {
			log4j.info(e);
			return false;
		}
		return true;
	}

	/**
	 * Method that attaches permissions for given user group
	 * 
	 * @param dboGroup
	 * @param permissionType
	 * @param permissions
	 * @param shouldCommit
	 * @param svr
	 * @param svc
	 * @throws SvException
	 * 
	 */
	public void attachPermissions(DbDataObject dboGroup, String permissionType, ArrayList<String> permissions,
			Boolean shouldCommit, SvReader svr, SvSecurity svc) throws SvException {
		if (setSidPermission(shouldCommit, dboGroup.getVal(VC.GROUP_NAME).toString(), svCONST.OBJECT_TYPE_GROUP,
				permissions, VC.GRANT, svr, svc))
			log4j.info(permissionType + " permissions granted.");
		else
			log4j.info(permissionType + " permissions not granted.");
	}

	/**
	 * Method that revokes permissions for given user group
	 * 
	 * @param dboGroup
	 * @param permissionType
	 * @param permissions
	 * @param shouldCommit
	 * @param svr
	 * @param svc
	 * @throws SvException
	 */
	public void revokePermissions(DbDataObject dboGroup, String permissionType, ArrayList<String> permissions,
			Boolean shouldCommit, SvReader svr, SvSecurity svc) throws SvException {
		if (setSidPermission(shouldCommit, dboGroup.getVal(VC.GROUP_NAME).toString(), svCONST.OBJECT_TYPE_GROUP,
				permissions, VC.REVOKE, svr, svc))
			log4j.info(permissionType + " permissions granted.");
		else
			log4j.info(permissionType + " permissions not granted.");
	}

	/**
	 * Method that install user groups and their proper access level of existing
	 * objects (permissions)
	 * 
	 * @param shouldCommit
	 * @param dbr
	 * @param dbw
	 * @param svr
	 * @param svw
	 * @param svc
	 * @throws SvException
	 */
	public void installACLpermissionsForUserGroups(boolean shouldCommit, DbReader dbr, DbWriter dbw, SvReader svr,
			SvWriter svw, SvSecurity svc) throws SvException {
		String userGroupType = null;
		String userGroupName = null;
		DbDataObject dboGroup = null;
		List<String> permissionsForUserGroups = new ArrayList<>();
		UserManager um = new UserManager();
		permissionsForUserGroups.add(disasterRegPermissions);
		permissionsForUserGroups.add(itemRegPermissions);
		permissionsForUserGroups.add(entityRegPermissions);
		permissionsForUserGroups.add(disasterCaseRegPermissions);
		permissionsForUserGroups.add(pdnaAdministratorsPermissions);
		permissionsForUserGroups.add(reportsPermissions);
		permissionsForUserGroups.add(valuatorsPermissions);
		ArrayList<String> svarogCoreTablePermissions = getSvarogCoreTablePermission(svr);
		for (String str : permissionsForUserGroups) {
			String item[] = str.split(":");
			if (item.length == 2) {
				String userGroupDetails[] = item[0].split(VC.COMMA);
				String userGroupPermissions = item[1];
				if (userGroupDetails.length == 2) {
					userGroupType = userGroupDetails[0].trim();
					userGroupName = userGroupDetails[1].trim();
					dboGroup = um.searchUserGroupInDb(svCONST.OBJECT_TYPE_GROUP, userGroupType, userGroupName, svr);
					if (dboGroup == null) {
						log4j.info("The group " + userGroupName + " does not exist in DB");
						continue;
					}
					// attach svarog core permissions
					attachPermissions(dboGroup, "SVAROG core", svarogCoreTablePermissions, shouldCommit, svr, svc);
					// attach custom group permissions
					attachPermissions(dboGroup, "User group custom",
							new ArrayList<String>(Arrays.asList(userGroupPermissions.split(VC.COMMA))), shouldCommit,
							svr, svc);
					svc.dbCommit();
				}
			}
		}
	}

	/**
	 * Method that creates custom ACL objects
	 * 
	 * @param dbr
	 * @param dbw
	 * @param svw
	 * @param svr
	 * @throws SvException
	 */
	public void createCustomAclObjects(DbReader dbr, DbWriter dbw, SvWriter svw, SvReader svr) throws SvException {
		dbw.createAclObject("custom.remove_disaster_claim", "custom.remove_disaster_claim", svCONST.OBJECT_TYPE_TABLE,
				VC.EXECUTE, true, dbr, svw, svr);
		dbw.createAclObject("custom.remove_asset_claim", "custom.remove_asset_claim", svCONST.OBJECT_TYPE_TABLE,
				VC.EXECUTE, true, dbr, svw, svr);
		dbw.createAclObject("card.dala_access", "card.dala_access", svCONST.OBJECT_TYPE_TABLE, VC.READ, true, dbr, svw,
				svr);
		dbw.createAclObject("custom.remove_disaster", "custom.remove_disaster", svCONST.OBJECT_TYPE_TABLE, VC.EXECUTE,
				true, dbr, svw, svr);
		dbw.createAclObject("custom.remove_item", "custom.remove_item", svCONST.OBJECT_TYPE_TABLE, VC.EXECUTE, true,
				dbr, svw, svr);
		dbw.createAclObject("custom.remove_entity", "custom.remove_entity", svCONST.OBJECT_TYPE_TABLE, VC.EXECUTE, true,
				dbr, svw, svr);
		dbw.createAclObject("card.spatial_access", "card.spatial_access", svCONST.OBJECT_TYPE_TABLE, VC.READ, true, dbr,
				svw, svr);
	}

	/**
	 * Method that create/constructs SVAROG SYS PARAM according input params
	 * 
	 * @param paramName
	 * @param paramValue
	 * @param paramType
	 * @return DbDataObject
	 */
	public DbDataObject createSysParam(String paramName, String paramValue, String paramType) {
		DbDataObject dboSysParam = new DbDataObject();
		dboSysParam.setObjectType(svCONST.OBJECT_TYPE_SYS_PARAMS);
		dboSysParam.setVal(VC.PARAM_NAME, paramName);
		dboSysParam.setVal(VC.PARAM_VALUE, paramValue);
		dboSysParam.setVal(VC.PARAM_TYPE, paramType);
		return dboSysParam;
	}

	/**
	 * Method that checks if SVAROG SYS PARAM exist
	 * 
	 * @param paramName
	 * @param svr       - SvReader instance
	 * @return Boolean
	 * @throws SvException
	 */
	public Boolean checkIfSysParamExists(String paramNameValue, SvReader svr) throws SvException {
		DbReader rdr = new DbReader();
		Boolean result = false;
		DbDataObject dbo = rdr.searchDbObjectBySingleFilter(svCONST.OBJECT_TYPE_SYS_PARAMS, VC.PARAM_NAME,
				paramNameValue, svr);
		if (dbo != null) {
			result = true;
		}
		return result;
	}

	/**
	 * Method that creates SVAROG SYS PARAM if does not exist
	 * 
	 * @param paramName
	 * @param paramValue
	 * @param paramType
	 * @param svw        - SvWriter instance
	 * @param svr        - SvReader instance
	 * @return
	 * @throws SvException
	 */
	public void createSysParamIfNotExist(String paramName, String paramValue, String paramType, boolean shouldCommit,
			SvWriter svw, SvReader svr) throws SvException {
		if (!checkIfSysParamExists(paramName, svr)) {
			DbDataObject dboSysParam = createSysParam(paramName, paramValue, paramType);
			svw.saveObject(dboSysParam, shouldCommit);
		}
	}

	/**
	 * Method that fetches the naits plugin
	 * 
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public DbDataObject getDalaPlugin(SvReader svr) throws SvException {
		DbReader rdr = new DbReader();
		DbDataObject plugin = null;
		plugin = rdr.searchDbObjectBySingleFilter(svCONST.OBJECT_TYPE_PERUN_PLUGIN, VC.CONTEXT_NAME, "dala", svr);
		return plugin;
	}

	/**
	 * Method that sets direct access to selected plugin
	 * 
	 * @param svr
	 * @param svw
	 * @throws SvException
	 */
	public void enableDirectAccessOnPlugin(SvReader svr, SvWriter svw) throws SvException {
		DbDataObject plugin = getDalaPlugin(svr);
		if (plugin != null && (plugin.getVal(VC.GUI_METADATA) == null)) {
			plugin.setVal(VC.GUI_METADATA, "{\"directAccess\":true}");
			svw.saveObject(plugin);
		}
	}

	/**
	 * Create default country currency
	 * 
	 * @param dbr
	 * @param svw
	 * @throws SvException
	 */
	public void createCountryCurrency(DbReader dbr, SvWriter svw, SvReader svr) throws SvException {
		Long objectType = SvReader.getTypeIdByName(VC.CURRENCY);
		DbDataArray currency = dbr.searchDbObjectsBySingleFilter(objectType, VC.CURRENCY_CODE, "KGS", svr);
		if (currency == null || currency.isEmpty()) {
			DbDataObject currencyObject = new DbDataObject();
			currencyObject.setObjectType(objectType);
			currencyObject.setVal(VC.CURRENCY_CODE, "KGS");
			svw.saveObject(currencyObject, true);
		}
	}

}
