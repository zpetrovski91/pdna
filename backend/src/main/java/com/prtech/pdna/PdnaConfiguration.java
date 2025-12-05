package com.prtech.pdna;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.prtech.svarog.SvLink;
import com.prtech.svarog.SvReader;
import com.prtech.svarog.SvSecurity;
import com.prtech.svarog.SvWriter;
import com.prtech.svarog.svCONST;
import com.prtech.svarog_common.DbDataArray;
import com.prtech.svarog_common.DbDataObject;
import com.prtech.svarog_common.DbSearchCriterion;
import com.prtech.svarog_common.DbSearchCriterion.DbCompareOperand;
import com.prtech.svarog_common.DbSearchExpression;
import com.prtech.svarog_interfaces.ISvConfiguration;
import com.prtech.svarog_interfaces.ISvCore;

public class PdnaConfiguration implements ISvConfiguration {

	static final Logger log4j = LogManager.getLogger(PdnaConfiguration.class.getName());

	@Override
	public int executionOrder(UpdateType updateType) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public String beforeSchemaUpdate(Connection conn, ISvCore core, String schema) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String beforeLabelsUpdate(Connection conn, ISvCore core, String schema) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String beforeCodesUpdate(Connection conn, ISvCore core, String schema) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String beforeTypesUpdate(Connection conn, ISvCore core, String schema) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String beforeLinkTypesUpdate(Connection conn, ISvCore core, String schema) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String beforeAclUpdate(Connection conn, ISvCore core, String schema) throws Exception {
		try (SvReader svr = (SvReader) core;
				SvWriter svw = new SvWriter(svr);
				SvSecurity svs = new SvSecurity(svr);
				SvLink svl = new SvLink(svr);) {
			DbReader reader = new DbReader();
			DbWriter dbw = new DbWriter();
			List<String> svarogTablesPermissions = new ArrayList<>();
			DbSearchExpression srchExpr = new DbSearchExpression();
			DatabaseCustomCongifuration dbc = new DatabaseCustomCongifuration();
			DbSearchCriterion filter = new DbSearchCriterion(VC.TABLE_NAME, DbCompareOperand.LIKE, "SVAROG%");
			srchExpr.addDbSearchItem(filter);
			DbDataArray dba = svr.getObjects(srchExpr, svCONST.OBJECT_TYPE_TABLE, null, 0, 0);
			for (DbDataObject dbo : dba.getItems()) {
				if (!(dbo.getVal(VC.TABLE_NAME).equals(VC.SVAROG_SID_ACL)
						|| dbo.getVal(VC.TABLE_NAME).equals(VC.SVAROG_ACL)
						|| dbo.getVal(VC.TABLE_NAME).equals(VC.SVAROG_USERS))) {
					svarogTablesPermissions.add(dbo.getVal(VC.TABLE_NAME).toString() + ".READ");
				}
			}
			DbDataObject dboCustomDalaAccess = reader.searchDbObjectBySingleFilter(svCONST.OBJECT_TYPE_ACL,
					VC.LABEL_CODE, "card.dala_access", svr);
			if (dboCustomDalaAccess == null) {
				dboCustomDalaAccess = new DbWriter().createCustomDboAcl("card.dala_access");
				svw.saveObject(dboCustomDalaAccess, true);
			}
			dbc.createSysParamIfNotExist("FRONTEND_ASSETS_LOCATION", "/pdna-assets", "java.lang.String", true, svw,
					svr);
			dbc.createSysParamIfNotExist(VC.SYS_CENTER, "{\"lat\": 41.294, \"lng\": 74.597}", "java.lang.String", true,
					svw, svr);
			dbc.createSysParamIfNotExist(VC.SYS_CRS, "EPSG:3857", "java.lang.String", true, svw, svr);
			dbc.enableDirectAccessOnPlugin(svr, svw);
			dbc.createCustomAclObjects(reader, dbw, svw, svr);
			dbc.createCountryCurrency(reader, svw, svr);
			dbc.createUsersAndGroups(dbw, svr, svw);
			dbc.installACLpermissionsForUserGroups(true, reader, dbw, svr, svw, svs);
		}
		return null;
	}

	@Override
	public String beforeSidAclUpdate(Connection conn, ISvCore core, String schema) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String afterUpdate(Connection conn, ISvCore core, String schema) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}
}
