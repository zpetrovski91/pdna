package com.prtech.pdna;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.locks.ReentrantLock;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.prtech.svarog.I18n;
import com.prtech.svarog.SvException;
import com.prtech.svarog.SvLink;
import com.prtech.svarog.SvLock;
import com.prtech.svarog.SvReader;
import com.prtech.svarog.SvUtil;
import com.prtech.svarog.SvWriter;
import com.prtech.svarog.svCONST;
import com.prtech.svarog_common.DbDataArray;
import com.prtech.svarog_common.DbDataObject;
import com.prtech.svarog_common.DbSearchCriterion;
import com.prtech.svarog_common.DbSearchExpression;
import com.prtech.svarog_common.ResponseHandler;
import com.prtech.svarog_common.DbSearchCriterion.DbCompareOperand;
import com.prtech.svarog_common.ResponseHandler.MessageType;

/**
 * Class that contains methods associated with SVAROG_USERS and
 * SVAROG_USER_GROUPS
 *
 */
public class UserManager {
	static final Logger log4j = LogManager.getLogger(UserManager.class.getName());

	/**
	 * Method that checks if a given user is admin
	 * 
	 * @param dboUser
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public Boolean checkIfAdmin(DbDataObject dboUser, SvReader svr) throws SvException {
		DbDataObject administratorsGroup = searchUserGroupInDb(svCONST.OBJECT_TYPE_GROUP, VC.ADMINISTRATORS,
				VC.ADMINISTRATORS, svr);
		DbDataObject link = DbReader.findLink(dboUser.getObjectId(), administratorsGroup.getObjectId(),
				VC.USER_DEFAULT_GROUP, svr);
		return link != null;
	}

	/**
	 * Method that attaches Organizational unit to User
	 * 
	 * @param orgUnitId
	 * @param jsonData
	 * @param sessionId
	 * @return
	 * @throws Exception
	 */
	public String attachUserToOrgUnit(String orgUnitId, JsonArray jsonData, String sessionId) throws Exception {
		String result = VC.dala_error_user_to_org_unit_attached;
		DbReader dbr = null;
		DbWriter dbw = null;
		DbDataObject dboOrgUnit = null;
		try (SvReader svr = new SvReader(sessionId); SvWriter svw = new SvWriter(svr); SvLink svl = new SvLink(svw)) {
			dbr = new DbReader();
			dbw = new DbWriter();
			dboOrgUnit = dbr.searchDbObjectBySingleFilter(svCONST.OBJECT_TYPE_ORG_UNITS, VC.NAME, orgUnitId, svr);
			if (dboOrgUnit == null) {
				throw (new SvException(VC.dala_error_org_unit_not_found, svr.getInstanceUser()));
			}
			for (int i = 0; i < jsonData.size(); i++) {
				JsonObject obj = jsonData.get(i).getAsJsonObject();
				DbDataObject dboUser = null;
				if (obj.get(VC.SVAROG_USERS + "." + VC.OBJECT_ID) != null) {
					dboUser = svr.getObjectById(obj.get(VC.SVAROG_USERS + "." + VC.OBJECT_ID).getAsLong(),
							svCONST.OBJECT_TYPE_USER, null);
				}
				if (dboUser == null) {
					throw (new SvException(VC.dala_error_obj_not_found, svr.getInstanceUser()));
				}
				ReentrantLock lock = null;
				try {
					lock = SvLock.getLock(String.valueOf(dboUser.getObjectId()), false, 0);
					if (lock == null) {
						throw (new SvException(VC.dala_error_object_used_by_other_session, svr.getInstanceUser()));
					}
					try {
						DbDataObject dbLinkType = SvLink.getLinkType(VC.POA, svCONST.OBJECT_TYPE_USER,
								dboOrgUnit.getObjectType());
						result = dbw.linkOrgUnitsWithUser(dboUser, dboOrgUnit, dbLinkType.getObjectId(), dbr, svl, svr,
								svw);
					} catch (SvException e) {
						log4j.info(e.getFormattedMessage());
					}
				} finally {
					if (lock != null) {
						SvLock.releaseLock(String.valueOf(dboUser.getObjectId()), lock);
					}
				}
			}
		}
		return result;
	}

	/**
	 * Method that detaches SVAROG_USER to SVAROG_ORG_UNIT
	 * 
	 * @param orgUnitId
	 * @param jsonData
	 * @param sessionId
	 * @return
	 * @throws Exception
	 */
	public ResponseHandler detachUserFromOrgUnit(String orgUnitId, JsonArray jsonData, String sessionId)
			throws Exception {
		DbReader dbr = null;
		DbWriter dbw = null;
		List<String> unitNames = null;
		StringBuilder result = null;
		String orgUnitName = VC.EMPTY_STRING;
		Boolean proceed = true;
		DbDataObject dbLinkObj = null;
		Long dboUserObjId = 0L;
		Long dboUnitObjId = 0L;
		ResponseHandler jrh = new ResponseHandler();
		try (SvReader svr = new SvReader(sessionId); SvWriter svw = new SvWriter(svr); SvLink svl = new SvLink(svw)) {
			svw.setAutoCommit(false);
			dbr = new DbReader();
			dbw = new DbWriter();
			unitNames = new ArrayList<>();
			result = new StringBuilder();
			DbDataObject dboOrgUnit = dbr.searchDbObjectBySingleFilter(svCONST.OBJECT_TYPE_ORG_UNITS, VC.NAME,
					orgUnitId, svr);
			if (dboOrgUnit == null) {
				throw (new SvException(VC.dala_error_org_unit_not_found, svr.getInstanceUser()));
			}
			dboUnitObjId = dboOrgUnit.getObjectId();
			for (int i = 0; i < jsonData.size(); i++) {
				JsonObject obj = jsonData.get(i).getAsJsonObject();
				DbDataObject dboUser = null;
				if (obj.get(VC.SVAROG_USERS + "." + VC.OBJECT_ID) != null) {
					dboUser = svr.getObjectById(obj.get(VC.SVAROG_USERS + "." + VC.OBJECT_ID).getAsLong(),
							svCONST.OBJECT_TYPE_USER, null);
				}
				if (dboUser == null) {
					throw (new SvException(VC.dala_error_obj_not_found, svr.getInstanceUser()));
				}
				dboUserObjId = dboUser.getObjectId();
				ReentrantLock lock = null;
				try {
					lock = SvLock.getLock(String.valueOf(dboUser.getObjectId()), false, 0);
					if (lock == null) {
						throw (new SvException(VC.dala_error_object_used_by_other_session, svr.getInstanceUser()));
					}
					try {
						DbDataObject dbLinkType = SvLink.getLinkType(VC.POA, dboUser.getObjectType(),
								dboOrgUnit.getObjectType());
						unitNames = dbr.getAllOrgUnitNamesPerUserNoSkip(dboUser, svr);
						for (String name : unitNames) {
							if (!name.equals(orgUnitId) && orgUnitId.startsWith(name)) {
								orgUnitName = dbr.findDboOrgUnitName(name, svr);
								result.append(I18n.getText(VC.dala_error_org_unit_child_of_attachment))
										.append(" is attached to ").append(orgUnitName).append(VC.NEW_LINE);
								proceed = false;
								break;
							}
						}
						if (proceed) {
							dbLinkObj = dbr.getLinkObject(dboUserObjId, dboUnitObjId, dbLinkType.getObjectId(), svr);
							if (dbLinkObj != null) {
								dbw.linkDelete(dboUser, dboOrgUnit, VC.POA, svr, svw);
								result.append(I18n.getText(VC.dala_success_detach_specified_user_to_org_unit))
										.append(VC.NEW_LINE);
							} else {
								result.append(I18n.getText(VC.dala_error_user_not_member_of_org_unit))
										.append(VC.NEW_LINE);
								proceed = false;
							}
						}
					} catch (SvException e) {
						log4j.info(e.getFormattedMessage());
					}
				} finally {
					if (lock != null) {
						SvLock.releaseLock(String.valueOf(dboUser.getObjectId()), lock);
					}
				}
			}
			if (proceed) {
				jrh.create(MessageType.SUCCESS, result.toString(), result.toString(), new JsonObject());
			} else {
				jrh.create(MessageType.ERROR, result.toString(), result.toString(), new JsonObject());
			}
			svw.dbCommit();
		}
		return jrh;
	}

	/**
	 * Method that checks if user group is already created, if not creates the USER
	 * GROUP
	 * 
	 * @param userGroupType
	 * @param userGroupName
	 * @param groupSecurityType
	 * @param email
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public DbDataObject createUserGroupIfNotExist(String userGroupType, String userGroupName, String groupSecurityType,
			String email, SvReader svr) throws SvException {
		DbDataObject tempUserGroup = searchUserGroupInDb(svCONST.OBJECT_TYPE_GROUP, userGroupType, userGroupName, svr);
		if (tempUserGroup == null) {
			tempUserGroup = createUserGroup(userGroupType, userGroupName, groupSecurityType, email);
		}
		return tempUserGroup;
	}

	/**
	 * Method for Searching userGroup object in database
	 * 
	 * @param objToSearchIn
	 * @param groupType
	 * @param groupName
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public DbDataObject searchUserGroupInDb(Long objToSearchIn, String groupType, String groupName, SvReader svr)
			throws SvException {
		DbDataObject result = null;
		DbSearchCriterion cr1 = new DbSearchCriterion(VC.GROUP_TYPE, DbCompareOperand.EQUAL, groupType);
		DbSearchCriterion cr2 = new DbSearchCriterion(VC.GROUP_NAME, DbCompareOperand.EQUAL, groupName);
		DbSearchExpression dbse = new DbSearchExpression().addDbSearchItem(cr1).addDbSearchItem(cr2);
		DbDataArray results = svr.getObjects(dbse, objToSearchIn, null, 0, 0);
		if (!results.isEmpty()) {
			result = results.get(0);
		}
		return result;
	}

	/**
	 * Method that creates USER GROUP with given parameters
	 * 
	 * @param groupType
	 * @param groupName
	 * @param groupSecurityType
	 * @param email
	 * @return
	 */
	public static DbDataObject createUserGroup(String groupType, String groupName, String groupSecurityType,
			String email) {
		DbDataObject dboGroup = new DbDataObject();
		dboGroup.setObjectType(svCONST.OBJECT_TYPE_GROUP);
		dboGroup.setVal(VC.GROUP_TYPE, groupType);
		dboGroup.setVal(VC.GROUP_UID, SvUtil.getUUID());
		dboGroup.setVal(VC.GROUP_NAME, groupName);
		dboGroup.setVal(VC.E_MAIL, email);
		dboGroup.setVal(VC.GROUP_SECURITY_TYPE, groupSecurityType);
		return dboGroup;
	}

	/**
	 * Method that checks existens of a user, and if the user doesn't exist, it
	 * creates the user
	 * 
	 * @param pin
	 * @param userName
	 * @param email
	 * @param password
	 * @param firstName
	 * @param lastName
	 * @param rdr
	 * @param dbw
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public DbDataObject createUserIfNotExist(String pin, String userName, String email, String password,
			String firstName, String lastName, DbWriter dbw, SvReader svr) throws SvException {
		DbDataObject dboUser = searchUserInDb(userName, svr);
		if (dboUser == null) {
			dboUser = dbw.createDefaultTestUser(userName, firstName, lastName, email, pin, password, svr);
			log4j.trace("USER:" + dboUser.getVal(VC.USER_NAME).toString() + ": created.");
		}
		return dboUser;
	}

	/**
	 * Method for Searching user object in database
	 * 
	 * @param usernameFromConfiguration - the userName to be searched
	 * @param svr                       - reference to the class that reads from
	 *                                  database
	 * @throws SvException
	 */
	public DbDataObject searchUserInDb(String usernameFromConfiguration, SvReader svr) throws SvException {
		DbReader rdr = new DbReader();
		DbDataObject existingUser = rdr.searchDbObjectBySingleFilter(svCONST.OBJECT_TYPE_USER, VC.USER_NAME,
				usernameFromConfiguration, svr);
		return existingUser;
	}

	/**
	 * Method that creates links between user and user group
	 * 
	 * @param user
	 * @param userGroup
	 * @param userGroupType
	 * @param finalDbDataArray
	 * @param svr
	 * @throws SvException
	 */
	public void createLinksBetweenUsersAndUserGroups(DbDataObject user, DbDataObject userGroupDefault,
			DbDataObject userGroupAdditional, DbDataArray finalDbDataArray, DbWriter dbw, SvReader svr)
			throws SvException {
		if (user.getObjectId() != 0L && userGroupDefault.getObjectId() != 0L
				&& userGroupAdditional.getObjectId() != 0L) {
			DbDataObject linkType = new DbDataObject();
			DbDataObject link = DbReader.findLink(user.getObjectId(), userGroupDefault.getObjectId(),
					VC.USER_DEFAULT_GROUP, svr);
			if (Objects.isNull(link)) {
				linkType = getUserLinkedToUserGroup(VC.USER_DEFAULT_GROUP);
				finalDbDataArray.addDataItem(dbw.createSvarogLink(linkType.getObjectId(), user, userGroupDefault));
			}
			String userName = user.getVal(VC.USER_NAME).toString();
			if (!userName.equals("ADMIN")) {
				link = DbReader.findLink(user.getObjectId(), userGroupAdditional.getObjectId(), VC.USER_GROUP, svr);
				if (Objects.isNull(link)) {
					linkType = getUserLinkedToUserGroup(VC.USER_GROUP);
					finalDbDataArray
							.addDataItem(dbw.createSvarogLink(linkType.getObjectId(), user, userGroupAdditional));
				}
			}
		}
	}

	/**
	 * Method that returns link type for user group membership
	 * 
	 * @param linkType - the name of the link type between the user and the user
	 *                 group
	 * @return
	 * @throws SvException
	 */
	public DbDataObject getUserLinkedToUserGroup(String linkType) throws SvException {
		DbDataObject linkTypeBetweenUserAndUserGroup = SvReader.getLinkType(linkType,
				SvReader.getTypeIdByName(VC.SVAROG_USERS), SvReader.getTypeIdByName(VC.SVAROG_USER_GROUPS));
		return linkTypeBetweenUserAndUserGroup;
	}

	/**
	 * Method that returns module cards per user
	 * 
	 * @param linkedUserGroups
	 * @return
	 */
	public List<String> displayModuleCardsPerUserGroup(DbDataArray linkedUserGroups) {
		String groupName = VC.EMPTY_STRING;
		List<String> moduleCards = new ArrayList<>();
		for (DbDataObject userGroup : linkedUserGroups.getItems()) {
			groupName = userGroup.getVal(VC.GROUP_NAME).toString();
			switch (groupName) {
			case VC.ADMINISTRATORS:
			case VC.PDNA_ADMINISTRATORS:
				moduleCards.addAll(Arrays.asList("disaster", "assets", "entity", "claim", "reports", "console"));
				break;
			case VC.INSPECTORS:
				moduleCards.addAll(Arrays.asList("disaster", "assets", "entity", "claim", "reports"));
				break;
			case VC.DISASTER_REG:
				moduleCards.addAll(Arrays.asList("disaster"));
				break;
			case VC.ITEM_REG:
				moduleCards.addAll(Arrays.asList("assets"));
				break;
			case VC.ENTITY_REG:
				moduleCards.addAll(Arrays.asList("entity"));
				break;
			case VC.DISASTER_CASE_REG:
			case VC.VALUATORS:
				moduleCards.addAll(Arrays.asList("claim"));
				break;
			case VC.REPORTS:
				moduleCards.addAll(Arrays.asList("reports"));
				break;
			}
		}
		if (!moduleCards.isEmpty()) {
			moduleCards = new ArrayList<String>(new LinkedHashSet<String>(moduleCards));
		}
		return moduleCards;
	}

	/**
	 * Method that returns all user groups for the specified user
	 * 
	 * @param userObjId
	 * @param svr
	 * @return
	 * @throws SvException
	 */
	public DbDataArray getAllUserGroupsPerUser(Long userObjId, SvReader svr) throws SvException {
		DbDataObject user = svr.getObjectById(userObjId, svCONST.OBJECT_TYPE_USER, null);
		svr.switchUser(user);
		DbDataArray userGroups = svr.getUserGroups();
		return userGroups;
	}
}
