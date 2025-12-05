package com.prtech.pdna;

import java.util.ArrayList;

import com.prtech.svarog.svCONST;
import com.prtech.svarog_common.DbDataField;
import com.prtech.svarog_common.DbDataField.DbFieldType;
import com.prtech.svarog_common.DbDataObject;
import com.prtech.svarog_common.DbDataTable;
import com.prtech.svarog_common.IDbInit;

public class DbInit implements IDbInit {

	private static DbDataTable addSortOrder(DbDataTable dbtt) {
		Integer order = 100;
		if (dbtt.getDbTableFields() != null)
			for (DbDataField dbf : dbtt.getDbTableFields()) {
				if (dbf != null && dbf.getSort_order() == null) {
					dbf.setSort_order(order);
					order = order + 100;
				}
			}
		return dbtt;
	}

	public static DbDataTable createEntity() {
		DbDataTable dbe = new DbDataTable();
		dbe.setDbTableName(VC.ENTITY);
		dbe.setDbRepoName("{MASTER_REPO}");
		dbe.setDbSchema("{DEFAULT_SCHEMA}");
		dbe.setIsSystemTable(false);
		dbe.setIsRepoTable(false);
		dbe.setLabel_code("entity.general");
		dbe.setUse_cache(false);

		// Column 1
		DbDataField dbf1 = new DbDataField();
		dbf1.setDbFieldName(VC.PKID);
		dbf1.setIsPrimaryKey(true);
		dbf1.setDbFieldType(DbFieldType.NUMERIC);
		dbf1.setDbFieldSize(18);
		dbf1.setDbFieldScale(0);
		dbf1.setIsNull(false);
		dbf1.setIsUnique(true);
		dbf1.setLabel_code("entity.pkid");

		// Column 2
		DbDataField dbf2 = new DbDataField();
		dbf2.setDbFieldName(VC.ENTITY_NAME);
		dbf2.setDbFieldType(DbFieldType.NVARCHAR);
		dbf2.setDbFieldSize(200);
		dbf2.setIsNull(false);
		dbf2.setIsUnique(false);
		dbf2.setLabel_code("entity.name");
		dbf2.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":170,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");
		dbf2.setSort_order(20010);

		// Column 3
		DbDataField dbf3 = new DbDataField();
		dbf3.setDbFieldName(VC.ADDITIONAL_NAME);
		dbf3.setDbFieldType(DbFieldType.NVARCHAR);
		dbf3.setDbFieldSize(200);
		dbf3.setIsNull(true);
		dbf3.setIsUnique(false);
		dbf3.setLabel_code("entity.additional_name");
		dbf3.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");
		dbf3.setSort_order(20015);

		// Column 4
		DbDataField dbf4 = new DbDataField();
		dbf4.setDbFieldName(VC.SURNAME);
		dbf4.setDbFieldType(DbFieldType.NVARCHAR);
		dbf4.setDbFieldSize(200);
		dbf4.setIsNull(true);
		dbf4.setIsUnique(false);
		dbf4.setLabel_code("entity.surname");
		dbf4.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":170,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");
		dbf4.setSort_order(20020);

		// Column 5
		DbDataField dbf5 = new DbDataField();
		dbf5.setDbFieldName(VC.ENTITY_TYPE);
		dbf5.setDbFieldType(DbFieldType.NVARCHAR);
		dbf5.setDbFieldSize(1);
		dbf5.setCode_list_user_code(VC.ENTITY_TYPE);
		dbf5.setIsNull(true);
		dbf5.setIsUnique(false);
		dbf5.setLabel_code("entity.type");
		dbf5.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":false,\"resizable\":false,\"editable\":false,\"uischema\":{\"ui:widget\":\"hidden\"}}}");
		dbf5.setSort_order(20025);

		// Column 6
		DbDataField dbf6 = new DbDataField();
		dbf6.setDbFieldName(VC.IDENTITY_CODE);
		dbf6.setDbFieldType(DbFieldType.NVARCHAR);
		dbf6.setDbFieldSize(50);
		dbf6.setIsNull(false);
		dbf6.setIsUnique(true);
		dbf6.setLabel_code("entity.identity_code");
		dbf6.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":120,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");
		dbf6.setSort_order(20030);

		// Column 7
		DbDataField dbf7 = new DbDataField();
		dbf7.setDbFieldName(VC.LOCATION);
		dbf7.setDbFieldType(DbFieldType.NVARCHAR);
		dbf7.setDbFieldSize(200);
		dbf7.setIsNull(true);
		dbf7.setIsUnique(false);
		dbf7.setLabel_code("entity.location");
		dbf7.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":220,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");
		dbf7.setSort_order(20045);

		// Column 8
		DbDataField dbf8 = new DbDataField();
		dbf8.setDbFieldName(VC.LOCATION_OBJ_ID);
		dbf8.setDbFieldType(DbFieldType.NUMERIC);
		dbf8.setDbFieldSize(18);
		dbf8.setIsNull(true);
		dbf8.setIsUnique(false);
		dbf8.setLabel_code("entity.location");
		dbf8.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":false,\"resizable\":false,\"editable\":false,\"uischema\":{\"ui:widget\":\"hidden\"}}}");
		dbf8.setSort_order(20050);

		// Column 11
		DbDataField dbf11 = new DbDataField();
		dbf11.setDbFieldName(VC.ADDRESS);
		dbf11.setDbFieldType(DbFieldType.NVARCHAR);
		dbf11.setDbFieldSize(100);
		dbf11.setIsNull(true);
		dbf11.setIsUnique(false);
		dbf11.setLabel_code("entity.address");
		dbf11.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":120,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");
		dbf11.setSort_order(20055);

		// Column 12
		DbDataField dbf12 = new DbDataField();
		dbf12.setDbFieldName(VC.STATE_REGISTRATION_ID);
		dbf12.setDbFieldType(DbFieldType.NVARCHAR);
		dbf12.setDbFieldSize(50);
		dbf12.setIsNull(true);
		dbf12.setIsUnique(false);
		dbf12.setLabel_code("entity.state_registration_id");
		dbf12.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"width\":170,\"sortable\":true,\"resizable\":true,\"editable\":true}}");
		dbf12.setSort_order(20070);

		// Column 13
		DbDataField dbf13 = new DbDataField();
		dbf13.setDbFieldName(VC.BPG);
		dbf13.setDbFieldType(DbFieldType.NVARCHAR);
		dbf13.setDbFieldSize(100);
		dbf13.setIsNull(true);
		dbf13.setIsUnique(false);
		dbf13.setLabel_code("entity.bpg");
		dbf13.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":240,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");
		dbf13.setSort_order(20075);

		// Column 14
		DbDataField dbf14 = new DbDataField();
		dbf14.setDbFieldName(VC.PHONE);
		dbf14.setDbFieldType(DbFieldType.NVARCHAR);
		dbf14.setDbFieldSize(50);
		dbf14.setIsNull(true);
		dbf14.setIsUnique(false);
		dbf14.setLabel_code("entity.phone");
		dbf14.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");
		dbf14.setSort_order(20060);

		// Column 15
		DbDataField dbf15 = new DbDataField();
		dbf15.setDbFieldName(VC.MOBILE);
		dbf15.setDbFieldType(DbFieldType.NVARCHAR);
		dbf15.setDbFieldSize(50);
		dbf15.setIsNull(true);
		dbf15.setIsUnique(false);
		dbf15.setLabel_code("entity.mobile");
		dbf15.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");
		dbf15.setSort_order(20065);

		// Column 16
		DbDataField dbf16 = new DbDataField();
		dbf16.setDbFieldName(VC.GENDER);
		dbf16.setDbFieldType(DbFieldType.NVARCHAR);
		dbf16.setDbFieldSize(1);
		dbf16.setCode_list_user_code("ENTITY_GENDER");
		dbf16.setIsNull(true);
		dbf16.setIsUnique(false);
		dbf16.setLabel_code("entity.gender");
		dbf16.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":80,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");
		dbf16.setSort_order(20040);

		// Column 17
		DbDataField dbf17 = new DbDataField();
		dbf17.setDbFieldName(VC.BIRTH_DATE);
		dbf17.setDbFieldType(DbFieldType.DATE);
		dbf17.setDbFieldSize(3);
		dbf17.setIsNull(true);
		dbf17.setIsUnique(false);
		dbf17.setLabel_code("entity.birth_date");
		dbf17.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":170,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");
		dbf17.setSort_order(20035);

		// Column 18
		DbDataField dbf18 = new DbDataField();
		dbf18.setDbFieldName(VC.NOTE);
		dbf18.setDbFieldType(DbFieldType.NVARCHAR);
		dbf18.setDbFieldSize(500);
		dbf18.setIsNull(true);
		dbf18.setIsUnique(false);
		dbf18.setLabel_code("entity.note");
		dbf18.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":false,\"resizable\":true,\"editable\":true,\"uischema\":{\"ui:widget\":\"hidden\"}}}");
		dbf18.setSort_order(20080);

		DbDataField[] dbTableFields = new DbDataField[16];
		dbTableFields[0] = dbf1;
		dbTableFields[1] = dbf2;
		dbTableFields[2] = dbf3;
		dbTableFields[3] = dbf4;
		dbTableFields[4] = dbf5;
		dbTableFields[5] = dbf6;
		dbTableFields[6] = dbf7;
		dbTableFields[7] = dbf8;
		dbTableFields[8] = dbf11;
		dbTableFields[9] = dbf12;
		dbTableFields[10] = dbf13;
		dbTableFields[11] = dbf14;
		dbTableFields[12] = dbf15;
		dbTableFields[13] = dbf16;
		dbTableFields[14] = dbf17;
		dbTableFields[15] = dbf18;
		dbe.setDbTableFields(dbTableFields);
		return dbe;
	}

	public static DbDataTable createAssetType() {
		DbDataTable dbe = new DbDataTable();
		dbe.setDbTableName(VC.ASSET_TYPE);
		dbe.setDbRepoName("{MASTER_REPO}");
		dbe.setDbSchema("{DEFAULT_SCHEMA}");
		dbe.setIsSystemTable(false);
		dbe.setIsRepoTable(false);
		dbe.setLabel_code("asset_type.general");
		dbe.setUse_cache(false);

		// Column 1
		DbDataField dbf1 = new DbDataField();
		dbf1.setDbFieldName(VC.PKID);
		dbf1.setIsPrimaryKey(true);
		dbf1.setDbFieldType(DbFieldType.NUMERIC);
		dbf1.setDbFieldSize(18);
		dbf1.setDbFieldScale(0);
		dbf1.setIsNull(false);
		dbf1.setIsUnique(true);
		dbf1.setLabel_code("asset_type.pkid");

		// Column 2
		DbDataField dbf2 = new DbDataField();
		dbf2.setDbFieldName(VC.SUBSECTOR);
		dbf2.setDbFieldType(DbFieldType.NVARCHAR);
		dbf2.setDbFieldSize(1);
		dbf2.setCode_list_user_code(VC.SUBSECTOR_CODELIST);
		dbf2.setIsNull(false);
		dbf2.setIsUnique(false);
		dbf2.setSort_order(200);
		dbf2.setLabel_code("asset_type.subsector");
		dbf2.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":130,\"visible\":true,\"resizable\":true,\"uischema\":{\"ui:readonly\":true,\"ui:widget\":\"DependencyDropdown\",\"parentCodeValue\":\"SUBSECTOR_CODELIST\",\"codelistName\":\"SUBSECTOR_CODELIST\",\"order\":0},\"editable\":true,\"grouppath\":\"asset_type.basic_info\"}}");

		// Column 3
		DbDataField dbf3 = new DbDataField();
		dbf3.setDbFieldName(VC.CATEGORY);
		dbf3.setDbFieldType(DbFieldType.NVARCHAR);
		dbf3.setDbFieldSize(2);
		dbf3.setCode_list_user_code(VC.SUBSECTOR_CATEGORY);
		dbf3.setIsNull(false);
		dbf3.setIsUnique(false);
		dbf3.setSort_order(202);
		dbf3.setLabel_code("asset_type.category");
		dbf3.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"uischema\":{\"ui:widget\":\"hidden\",\"dependentOnField\":\"SUBSECTOR\",\"parentCodeValue\":\"SUBSECTOR_CATEGORY\",\"codelistName\":\"SUBSECTOR_CATEGORY\",\"order\":1},\"editable\":true,\"grouppath\":\"asset_type.basic_info\"}}");
		// Column 4
		DbDataField dbf4 = new DbDataField();
		dbf4.setDbFieldName(VC.ADDITIONAL);
		dbf4.setDbFieldType(DbFieldType.NVARCHAR);
		dbf4.setDbFieldSize(4);
		dbf4.setCode_list_user_code(VC.ASSET_TYPE_ADDITIONAL);
		dbf4.setIsNull(true);
		dbf4.setIsUnique(false);
		dbf4.setSort_order(206);
		dbf4.setLabel_code("asset_type.additional");
		dbf4.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":170,\"visible\":true,\"sortable\":true,\"resizable\":true,\"uischema\":{\"ui:widget\":\"hidden\",\"dependentOnField\":\"TYPE\",\"parentCodeValue\":\"ASSET_TYPE.ADDITIONAL\",\"codelistName\":\"ASSET_TYPE.ADDITIONAL\",\"order\":3},\"editable\":true,\"grouppath\":\"asset_type.basic_info\"}}");

		// Column 5
		DbDataField dbf5 = new DbDataField();
		dbf5.setDbFieldName(VC.TYPE);
		dbf5.setDbFieldType(DbFieldType.NVARCHAR);
		dbf5.setDbFieldSize(3); //
		dbf5.setCode_list_user_code(VC.ASSET_TYPE_TYPE);
		dbf5.setIsNull(true);
		dbf5.setIsUnique(false);
		dbf5.setSort_order(204);
		dbf5.setLabel_code("asset_type.type");
		dbf5.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":120,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"uischema\":{\"ui:widget\":\"hidden\",\"dependentOnField\":\"CATEGORY\",\"parentCodeValue\":\"ASSET_TYPE.TYPE\",\"codelistName\":\"ASSET_TYPE.TYPE\",\"order\":2},\"grouppath\":\"asset_type.basic_info\"}}");

		// Column 6
		DbDataField dbf6 = new DbDataField();
		dbf6.setDbFieldName(VC.NAME);
		dbf6.setDbFieldType(DbFieldType.NVARCHAR);
		dbf6.setDbFieldSize(100);
		dbf6.setIsNull(false);
		dbf6.setIsUnique(false);
		dbf6.setSort_order(208);
		dbf6.setLabel_code("asset_type.name");
		dbf6.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":160,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"asset_type.basic_info\"}}");

		// Column 7
		DbDataField dbf7 = new DbDataField();
		dbf7.setDbFieldName(VC.ASSET_NAME);
		dbf7.setDbFieldType(DbFieldType.NVARCHAR);
		dbf7.setDbFieldSize(402);
		dbf7.setIsNull(true);
		dbf7.setIsUnique(false);
		dbf7.setSort_order(210);
		dbf7.setLabel_code("asset_type.asset_name");
		dbf7.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":false,\"resizable\":false,\"editable\":false,\"uischema\":{\"ui:widget\":\"hidden\"}}}");

		// Column 8
		DbDataField dbf8 = new DbDataField();
		dbf8.setDbFieldName(VC.UNIT);
		dbf8.setDbFieldType(DbFieldType.NVARCHAR);
		dbf8.setDbFieldSize(2);
		dbf8.setCode_list_user_code(VC.UNIT);
		dbf8.setIsNull(false);
		dbf8.setIsUnique(false);
		dbf8.setSort_order(215);
		dbf8.setLabel_code("unit");
		dbf8.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":130,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"asset_type.basic_info\"}}");

		// Column 9
		DbDataField dbf9 = new DbDataField();
		dbf9.setDbFieldName(VC.CURRENCY);
		dbf9.setDbFieldType(DbFieldType.NVARCHAR);
		dbf9.setDbFieldSize(1);
		dbf9.setCode_list_user_code(VC.CURRENCY);
		dbf9.setIsNull(false);
		dbf9.setIsUnique(false);
		dbf9.setSort_order(220);
		dbf9.setLabel_code("currency");
		dbf9.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":100,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"asset_type.basic_info\",\"uischema\":{\"ui:readonly\":true},\"default\":\"3\"}}");

		// Column 10
		DbDataField dbf10 = new DbDataField();
		dbf10.setDbFieldName(VC.REPLACEMENT_COST_UNIT);
		dbf10.setDbFieldType(DbFieldType.NUMERIC);
		dbf10.setDbFieldSize(18);
		dbf10.setDbFieldScale(2);
		dbf10.setIsNull(true);
		dbf10.setIsUnique(false);
		dbf10.setSort_order(225);
		dbf10.setLabel_code("asset_type.replacement_cost_unit");
		dbf10.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"width\":210,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"asset_type.evaluation_fields\"}}");

		// Column 11
		DbDataField dbf11 = new DbDataField();
		dbf11.setDbFieldName(VC.STANDARD_RECOVERY);
		dbf11.setDbFieldType(DbFieldType.NUMERIC);
		dbf11.setDbFieldSize(18);
		dbf11.setDbFieldScale(2);
		dbf11.setIsNull(true);
		dbf11.setIsUnique(false);
		dbf11.setSort_order(230);
		dbf11.setLabel_code("asset_type.standard_recovery");
		dbf11.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"width\":370,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"asset_type.evaluation_fields\"}}");

		// Column 12
		DbDataField dbf12 = new DbDataField();
		dbf12.setDbFieldName(VC.CATCH_PER_DAY);
		dbf12.setDbFieldType(DbFieldType.NUMERIC);
		dbf12.setDbFieldSize(18);
		dbf12.setDbFieldScale(2);
		dbf12.setIsNull(true);
		dbf12.setIsUnique(false);
		dbf12.setSort_order(235);
		dbf12.setLabel_code("asset_type.catch_per_day");
		dbf12.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"width\":210,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"asset_type.basic_info\"}}");

		// Column 13
		DbDataField dbf13 = new DbDataField();
		dbf13.setDbFieldName(VC.EXPECTED_YIELD);
		dbf13.setDbFieldType(DbFieldType.NUMERIC);
		dbf13.setDbFieldSize(18);
		dbf13.setDbFieldScale(2);
		dbf13.setIsNull(true);
		dbf13.setIsUnique(false);
		dbf13.setSort_order(240);
		dbf13.setLabel_code("asset_type.expected_yield");
		dbf13.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"width\":180,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"asset_type.evaluation_fields\"}}");

		// Column 14
		DbDataField dbf14 = new DbDataField();
		dbf14.setDbFieldName(VC.ESTIMATED_PRICE);
		dbf14.setDbFieldType(DbFieldType.NUMERIC);
		dbf14.setDbFieldSize(18);
		dbf14.setDbFieldScale(2);
		dbf14.setIsNull(true);
		dbf14.setIsUnique(false);
		dbf14.setSort_order(245);
		dbf14.setLabel_code("asset_type.estimated_price");
		dbf14.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"width\":210,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"asset_type.evaluation_fields\"}}");

		// Column 15
		DbDataField dbf15 = new DbDataField();
		dbf15.setDbFieldName(VC.STD_INCOME_PER_UNIT);
		dbf15.setDbFieldType(DbFieldType.NUMERIC);
		dbf15.setDbFieldSize(18);
		dbf15.setDbFieldScale(2);
		dbf15.setIsNull(true);
		dbf15.setIsUnique(false);
		dbf15.setSort_order(250);
		dbf15.setLabel_code("asset_type.std_income_per_unit");
		dbf15.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"width\":400,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"asset_type.basic_info\"}}");

		// Column 16
		DbDataField dbf16 = new DbDataField();
		dbf16.setDbFieldName(VC.TIME_UNIT);
		dbf16.setDbFieldType(DbFieldType.NVARCHAR);
		dbf16.setDbFieldSize(10);
		dbf16.setIsNull(true);
		dbf16.setSort_order(255);
		dbf16.setCode_list_user_code(VC.TIME_UNITS);
		dbf16.setLabel_code("asset_type.time_unit");
		dbf16.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":100,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"asset_type.basic_info\"}}");

		// Column 17
		DbDataField dbf17 = new DbDataField();
		dbf17.setDbFieldName(VC.NOTE);
		dbf17.setDbFieldType(DbFieldType.NVARCHAR);
		dbf17.setDbFieldSize(500);
		dbf17.setIsNull(true);
		dbf17.setIsUnique(false);
		dbf17.setSort_order(260);
		dbf17.setLabel_code("asset_type.note");
		dbf17.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":false,\"resizable\":true,\"editable\":true,\"uischema\":{\"ui:widget\":\"textarea\"},\"grouppath\":\"asset_type.note\"}}");

		// Column 18
		DbDataField dbf18 = new DbDataField();
		dbf18.setDbFieldName(VC.SENDAI_CATEGORY);
		dbf18.setDbFieldType(DbFieldType.NVARCHAR);
		dbf18.setDbFieldSize(10);
		dbf18.setIsNull(true);
		dbf18.setSort_order(270);
		dbf18.setCode_list_user_code(VC.SENDAI_CATEGORY);
		dbf18.setLabel_code("asset_type.sendai_category");
		dbf18.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":100,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"asset_type.basic_info\"}}");

		DbDataField[] dbTableFields = new DbDataField[18];
		dbTableFields[0] = dbf1;
		dbTableFields[1] = dbf2;
		dbTableFields[2] = dbf3;
		dbTableFields[3] = dbf4;
		dbTableFields[4] = dbf5;
		dbTableFields[5] = dbf6;
		dbTableFields[6] = dbf7;
		dbTableFields[7] = dbf8;
		dbTableFields[8] = dbf9;
		dbTableFields[9] = dbf10;
		dbTableFields[10] = dbf11;
		dbTableFields[11] = dbf12;
		dbTableFields[12] = dbf13;
		dbTableFields[13] = dbf14;
		dbTableFields[14] = dbf15;
		dbTableFields[15] = dbf16;
		dbTableFields[16] = dbf17;
		dbTableFields[17] = dbf18;
		dbe.setDbTableFields(dbTableFields);
		return dbe;
	}

	public static DbDataTable createAssetClaim() {
		DbDataTable dbe = new DbDataTable();
		dbe.setDbTableName(VC.ASSET_CLAIM);
		dbe.setDbRepoName("{MASTER_REPO}");
		dbe.setDbSchema("{DEFAULT_SCHEMA}");
		dbe.setIsSystemTable(false);
		dbe.setIsRepoTable(false);
		dbe.setLabel_code("asset_claim.general");
		dbe.setUse_cache(false);
		dbe.setParentName(VC.DISASTER_CLAIM);

		// Column 1
		DbDataField dbf1 = new DbDataField();
		dbf1.setDbFieldName(VC.PKID);
		dbf1.setIsPrimaryKey(true);
		dbf1.setDbFieldType(DbFieldType.NUMERIC);
		dbf1.setDbFieldSize(18);
		dbf1.setDbFieldScale(0);
		dbf1.setIsNull(false);
		dbf1.setIsUnique(true);
		dbf1.setLabel_code("asset_claim.pkid");

		// Column 2
		DbDataField dbf2 = new DbDataField();
		dbf2.setDbFieldName(VC.ASSET_TYPE_ID);
		dbf2.setDbFieldType(DbFieldType.NUMERIC);
		dbf2.setDbFieldSize(18);
		dbf2.setIsNull(true);
		dbf2.setIsUnique(false);
		dbf2.setLabel_code("asset_claim.asset_type_id");
		dbf2.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":false,\"resizable\":false,\"editable\":false,\"uischema\":{\"ui:widget\":\"hidden\"}}}");

		// Column 3
		DbDataField dbf3 = new DbDataField();
		dbf3.setDbFieldName(VC.PROPERTY_NAME);
		dbf3.setDbFieldType(DbFieldType.NVARCHAR);
		dbf3.setDbFieldSize(250);
		dbf3.setIsNull(true);
		dbf3.setIsUnique(false);
		dbf3.setSort_order(502);
		dbf3.setLabel_code("asset_claim.property_name");
		dbf3.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"damaged_destroyed_units\"}}");

		// Column 4
		DbDataField dbf4 = new DbDataField();
		dbf4.setDbFieldName(VC.COMMODITY_OR_ASSET);
		dbf4.setDbFieldType(DbFieldType.NVARCHAR);
		dbf4.setDbFieldSize(402);
		dbf4.setIsNull(true);
		dbf4.setIsUnique(false);
		dbf4.setSort_order(504);
		dbf4.setLabel_code("asset_claim.commodity_or_asset");
		dbf4.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"damaged_destroyed_units\"}}");

		// Column 5
		DbDataField dbf5 = new DbDataField();
		dbf5.setDbFieldName(VC.CADASTRAL_MUNIC);
		dbf5.setDbFieldType(DbFieldType.NVARCHAR);
		dbf5.setDbFieldSize(100);
		dbf5.setIsNull(true);
		dbf5.setIsUnique(false);
		dbf5.setSort_order(512);
		dbf5.setLabel_code("asset_claim.cadastral_munic");
		dbf5.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"asset_claim_location_info\"}}");

		// Column 6
		DbDataField dbf6 = new DbDataField();
		dbf6.setDbFieldName(VC.CADASTRAL_DIVISION);
		dbf6.setDbFieldType(DbFieldType.NVARCHAR);
		dbf6.setDbFieldSize(100);
		dbf6.setIsNull(true);
		dbf6.setIsUnique(false);
		dbf6.setSort_order(514);
		dbf6.setLabel_code("asset_claim.cadastral_division");
		dbf6.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"asset_claim_location_info\"}}");

		// Column 7
		DbDataField dbf7 = new DbDataField();
		dbf7.setDbFieldName(VC.CADASTRAL_PARCEL);
		dbf7.setDbFieldType(DbFieldType.NVARCHAR);
		dbf7.setDbFieldSize(100);
		dbf7.setIsUnique(false);
		dbf7.setSort_order(516);
		dbf7.setLabel_code("asset_claim.cadastral_parcel");
		dbf7.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"asset_claim_location_info\"}}");

		// Column 8
		DbDataField dbf8 = new DbDataField();
		dbf8.setDbFieldName(VC.UNIT);
		dbf8.setDbFieldType(DbFieldType.NVARCHAR);
		dbf8.setDbFieldSize(2);
		dbf8.setCode_list_user_code(VC.UNIT);
		dbf8.setIsNull(true);
		dbf8.setIsUnique(false);
		dbf8.setSort_order(506);
		dbf8.setLabel_code("unit");
		dbf8.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":100,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"uischema\":{\"ui:readonly\":true},\"grouppath\":\"damaged_destroyed_units\"}}");

		// Column 9
		DbDataField dbf9 = new DbDataField();
		dbf9.setDbFieldName(VC.DAMAGED_UNITS);
		dbf9.setDbFieldType(DbFieldType.NUMERIC);
		dbf9.setDbFieldSize(18);
		dbf9.setDbFieldScale(2);
		dbf9.setIsNull(false);
		dbf9.setIsUnique(false);
		dbf9.setSort_order(520);
		dbf9.setLabel_code("cld_basic.damaged_units");
		dbf9.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":180,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"uischema\":{\"ui:classNames\":\"damaged-units\"},\"grouppath\":\"damaged_destroyed_units\"}}");

		// Column 10
		DbDataField dbf10 = new DbDataField();
		dbf10.setDbFieldName(VC.DESTROYED_UNITS);
		dbf10.setDbFieldType(DbFieldType.NUMERIC);
		dbf10.setDbFieldSize(18);
		dbf10.setDbFieldScale(2);
		dbf10.setIsNull(false);
		dbf10.setIsUnique(false);
		dbf10.setSort_order(522);
		dbf10.setLabel_code("cld_basic.destroyed_units");
		dbf10.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":180,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"uischema\":{\"ui:classNames\":\"destroyed-units\"},\"grouppath\":\"damaged_destroyed_units\"}}");

		// Column 11
		DbDataField dbf11 = new DbDataField();
		dbf11.setDbFieldName(VC.NOTE);
		dbf11.setDbFieldType(DbFieldType.NVARCHAR);
		dbf11.setDbFieldSize(500);
		dbf11.setIsNull(true);
		dbf11.setIsUnique(false);
		dbf11.setSort_order(10043);
		dbf11.setLabel_code("asset_claim.note");
		dbf11.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":false,\"resizable\":true,\"editable\":true,\"uischema\":{\"ui:widget\":\"hidden\"}}}");

		// Column 12
		DbDataField dbf12 = new DbDataField();
		dbf12.setDbFieldName(VC.C_DAMAGED_UNITS);
		dbf12.setDbFieldType(DbFieldType.NUMERIC);
		dbf12.setDbFieldSize(18);
		dbf12.setDbFieldScale(2);
		dbf12.setIsNull(true);
		dbf12.setIsUnique(false);
		dbf12.setLabel_code("cld_basic.c_damaged_units");
		dbf12.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":180,\"visible\":false,\"sortable\":true,\"resizable\":true,\"editable\":true,\"uischema\":{\"ui:widget\":\"hidden\"}}}");

		// Column 13
		DbDataField dbf13 = new DbDataField();
		dbf13.setDbFieldName(VC.C_DESTROYED_UNITS);
		dbf13.setDbFieldType(DbFieldType.NUMERIC);
		dbf13.setDbFieldSize(18);
		dbf13.setDbFieldScale(2);
		dbf13.setIsNull(true);
		dbf13.setIsUnique(false);
		dbf13.setLabel_code("cld_basic.c_destroyed_units");
		dbf13.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":180,\"visible\":false,\"sortable\":true,\"resizable\":true,\"editable\":true,\"uischema\":{\"ui:widget\":\"hidden\"}}}");

		// Column 14
		DbDataField dbf14 = new DbDataField();
		dbf14.setDbFieldName(VC.CLD_OBJECT_ID);
		dbf14.setDbFieldType(DbFieldType.NUMERIC);
		dbf14.setDbFieldSize(18);
		dbf14.setIsNull(true);
		dbf14.setIsUnique(false);
		dbf14.setLabel_code("asset_claim.cld_id");
		dbf14.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":false,\"resizable\":false,\"editable\":false,\"uischema\":{\"ui:widget\":\"hidden\"}}}");

		// Column 15
		DbDataField dbf15 = new DbDataField();
		dbf15.setDbFieldName(VC.LOCATION);
		dbf15.setDbFieldType(DbFieldType.NVARCHAR);
		dbf15.setDbFieldSize(200);
		dbf15.setIsNull(true);
		dbf15.setIsUnique(false);
		dbf15.setSort_order(510);
		dbf15.setLabel_code("asset_claim.location");
		dbf15.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":220,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"asset_claim_location_info\"}}");

		// Column 16
		DbDataField dbf16 = new DbDataField();
		dbf16.setDbFieldName(VC.LOCATION_OBJ_ID);
		dbf16.setDbFieldType(DbFieldType.NUMERIC);
		dbf16.setDbFieldSize(18);
		dbf16.setIsNull(true);
		dbf16.setIsUnique(false);
		dbf16.setLabel_code("asset_claim.location");
		dbf16.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":false,\"resizable\":false,\"editable\":false,\"uischema\":{\"ui:widget\":\"hidden\"}}}");

		// Column 17
		DbDataField dbf17 = new DbDataField();
		dbf17.setDbFieldName(VC.LATITUDE);
		dbf17.setDbFieldType(DbFieldType.NUMERIC);
		dbf17.setDbFieldSize(18);
		dbf17.setDbFieldScale(4);
		dbf17.setIsNull(true);
		dbf17.setIsUnique(false);
		dbf17.setSort_order(517);
		dbf17.setLabel_code("asset_claim.latitude");
		dbf17.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":true,\"resizable\":false,\"editable\":false,\"grouppath\":\"asset_claim_location_info\"}}");

		// Column 18
		DbDataField dbf18 = new DbDataField();
		dbf18.setDbFieldName(VC.LONGITUDE);
		dbf18.setDbFieldType(DbFieldType.NUMERIC);
		dbf18.setDbFieldSize(18);
		dbf18.setDbFieldScale(4);
		dbf18.setIsNull(true);
		dbf18.setIsUnique(false);
		dbf18.setSort_order(518);
		dbf18.setLabel_code("asset_claim.longitude");
		dbf18.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":true,\"resizable\":false,\"editable\":false,\"grouppath\":\"asset_claim_location_info\"}}");

		// Column 19
		DbDataField dbf19 = new DbDataField();
		dbf19.setDbFieldName(VC.UNITS_BEFORE);
		dbf19.setDbFieldType(DbFieldType.NUMERIC);
		dbf19.setDbFieldSize(18);
		dbf19.setDbFieldScale(2);
		dbf19.setIsNull(true);
		dbf19.setIsUnique(false);
		dbf19.setSort_order(524);
		dbf19.setLabel_code("asset_claim.units_before");
		dbf19.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":180,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"uischema\":{\"ui:classNames\":\"total-units\"},\"grouppath\":\"damaged_destroyed_units\"}}");

		DbDataField[] dbTableFields = new DbDataField[19];
		dbTableFields[0] = dbf1;
		dbTableFields[1] = dbf2;
		dbTableFields[2] = dbf3;
		dbTableFields[3] = dbf4;
		dbTableFields[4] = dbf5;
		dbTableFields[5] = dbf6;
		dbTableFields[6] = dbf7;
		dbTableFields[7] = dbf8;
		dbTableFields[8] = dbf9;
		dbTableFields[9] = dbf10;
		dbTableFields[10] = dbf11;
		dbTableFields[11] = dbf12;
		dbTableFields[12] = dbf13;
		dbTableFields[13] = dbf14;
		dbTableFields[14] = dbf15;
		dbTableFields[15] = dbf16;
		dbTableFields[16] = dbf17;
		dbTableFields[17] = dbf18;
		dbTableFields[18] = dbf19;
		dbe.setDbTableFields(dbTableFields);
		return dbe;
	}

	public static DbDataTable createCLDBasic() {
		DbDataTable dbe = new DbDataTable();
		dbe.setDbTableName(VC.CLD_BASIC);
		dbe.setDbRepoName("{MASTER_REPO}");
		dbe.setDbSchema("{DEFAULT_SCHEMA}");
		dbe.setIsSystemTable(false);
		dbe.setIsRepoTable(false);
		dbe.setLabel_code("cld_basic.general");
		dbe.setUse_cache(false);

		// Column 1
		DbDataField dbf1 = new DbDataField();
		dbf1.setDbFieldName(VC.PKID);
		dbf1.setIsPrimaryKey(true);
		dbf1.setDbFieldType(DbFieldType.NUMERIC);
		dbf1.setDbFieldSize(18);
		dbf1.setDbFieldScale(0);
		dbf1.setIsNull(false);
		dbf1.setIsUnique(true);
		dbf1.setLabel_code("cld_basic.pkid");

		// Column 2
		DbDataField dbf2 = new DbDataField();
		dbf2.setDbFieldName(VC.ASSET_TYPE_ID);
		dbf2.setDbFieldType(DbFieldType.NUMERIC);
		dbf2.setDbFieldSize(18);
		dbf2.setIsNull(true);
		dbf2.setIsUnique(false);
		dbf2.setLabel_code("cld_basic.asset_type_id");
		dbf2.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":false,\"resizable\":false,\"editable\":false,\"uischema\":{\"ui:widget\":\"hidden\"}}}");

		// Column 3
		DbDataField dbf3 = new DbDataField();
		dbf3.setDbFieldName(VC.SUBSECTOR);
		dbf3.setDbFieldType(DbFieldType.NVARCHAR);
		dbf3.setDbFieldSize(1);
		dbf3.setCode_list_user_code(VC.SUBSECTOR_CODELIST);
		dbf3.setIsNull(true);
		dbf3.setIsUnique(false);
		dbf3.setLabel_code("cld_basic.subsector");
		dbf3.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":false,\"sortable\":true,\"resizable\":true,\"editable\":true,\"uischema\":{\"ui:widget\":\"hidden\"}}}");

		// Column 4
		DbDataField dbf4 = new DbDataField();
		dbf4.setDbFieldName(VC.YIELD_REDUCTION);
		dbf4.setDbFieldType(DbFieldType.NUMERIC);
		dbf4.setDbFieldSize(18);
		dbf4.setDbFieldScale(2);
		dbf4.setIsNull(true);
		dbf4.setIsUnique(false);
		dbf4.setLabel_code("cld_basic.yield_reduction");
		dbf4.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":180,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"uischema\":{\"ui:classNames\":\"damaged-units\"},\"grouppath\":\"DISASTER_EFFECTS\"}}");

		// Column 5
		DbDataField dbf5 = new DbDataField();
		dbf5.setDbFieldName(VC.RECOVERY_COST);
		dbf5.setDbFieldType(DbFieldType.NUMERIC);
		dbf5.setDbFieldSize(18);
		dbf5.setDbFieldScale(2);
		dbf5.setIsNull(true);
		dbf5.setIsUnique(false);
		dbf5.setLabel_code("cld_basic.recovery_cost");
		dbf5.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":180,\"visible\":true,\"sortable\":true,\"resizable\":true,\"uischema\":{\"ui:classNames\":\"damaged-units\"},\"editable\":true,\"grouppath\":\"PRICES_AND_COSTS\"}}");

		// Column6
		DbDataField dbf6 = new DbDataField();
		dbf6.setDbFieldName(VC.RETURN_REVENUE);
		dbf6.setDbFieldType(DbFieldType.NUMERIC);
		dbf6.setDbFieldSize(18);
		dbf6.setDbFieldScale(2);
		dbf6.setIsNull(true);
		dbf6.setIsUnique(false);
		dbf6.setLabel_code("cld_basic.return_revenue");
		dbf6.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":180,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"uischema\":{\"ui:classNames\":\"destroyed-units\"},\"grouppath\":\"PRICES_AND_COSTS\"}}");

		// Column 7
		DbDataField dbf7 = new DbDataField();
		dbf7.setDbFieldName(VC.CLD_ID);
		dbf7.setDbFieldType(DbFieldType.NVARCHAR);
		dbf7.setDbFieldSize(18);
		dbf7.setIsNull(true);
		dbf7.setIsUnique(false);
		dbf7.setLabel_code("cld_basic.cld_id");
		dbf7.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":false,\"resizable\":false,\"editable\":false,\"uischema\":{\"ui:widget\":\"hidden\"}}}");

		// Column 8
		DbDataField dbf8 = new DbDataField();
		dbf8.setDbFieldName(VC.REPLACEMENT_COST);
		dbf8.setDbFieldType(DbFieldType.NUMERIC);
		dbf8.setDbFieldSize(18);
		dbf8.setDbFieldScale(2);
		dbf8.setIsNull(true);
		dbf8.setIsUnique(false);
		dbf8.setLabel_code("cld_basic.replacement_cost");
		dbf8.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":180,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"uischema\":{\"ui:classNames\":\"destroyed-units\"},\"grouppath\":\"PRICES_AND_COSTS\"}}");

		// Column 9
		DbDataField dbf9 = new DbDataField();
		dbf9.setDbFieldName(VC.STD_ANNUAL_INCOME);
		dbf9.setDbFieldType(DbFieldType.NUMERIC);
		dbf9.setDbFieldSize(18);
		dbf9.setDbFieldScale(2);
		dbf9.setIsNull(true);
		dbf9.setIsUnique(false);
		dbf9.setSort_order(227);
		dbf9.setLabel_code("cld_basic.std_income_per_unit");
		dbf9.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"width\":250,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		DbDataField[] dbTableFields = new DbDataField[9];
		dbTableFields[0] = dbf1;
		dbTableFields[1] = dbf2;
		dbTableFields[2] = dbf3;
		dbTableFields[3] = dbf4;
		dbTableFields[4] = dbf5;
		dbTableFields[5] = dbf6;
		dbTableFields[6] = dbf7;
		dbTableFields[7] = dbf8;
		dbTableFields[8] = dbf9;
		dbe.setDbTableFields(dbTableFields);
		return dbe;
	}

	public static DbDataTable createCLDCropsAnnual() {
		DbDataTable dbe = new DbDataTable();
		dbe.setDbTableName(VC.CLD_CROPS_ANNUAL);
		dbe.setDbRepoName("{MASTER_REPO}");
		dbe.setDbSchema("{DEFAULT_SCHEMA}");
		dbe.setIsSystemTable(false);
		dbe.setIsRepoTable(false);
		dbe.setLabel_code("cld_crops_annual.general");
		dbe.setUse_cache(false);

		// Column 1
		DbDataField dbf1 = new DbDataField();
		dbf1.setDbFieldName(VC.PKID);
		dbf1.setIsPrimaryKey(true);
		dbf1.setDbFieldType(DbFieldType.NUMERIC);
		dbf1.setDbFieldSize(18);
		dbf1.setDbFieldScale(0);
		dbf1.setIsNull(false);
		dbf1.setIsUnique(true);
		dbf1.setLabel_code("cld_crops_annual.pkid");

		// Column 2
		DbDataField dbf2 = new DbDataField();
		dbf2.setDbFieldName(VC.IS_REPLANT_POSSIBLE);
		dbf2.setDbFieldType(DbFieldType.BOOLEAN);
		dbf2.setIsNull(true);
		dbf2.setSort_order(208);
		dbf2.setLabel_code("cld_crops_annual.is_replant_possible");
		dbf2.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":180,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"uischema\":{\"ui:classNames\":\"destroyed-units\"},\"grouppath\":\"DISASTER_EFFECTS\"}}");

		// Column 4
		DbDataField dbf3 = new DbDataField();
		dbf3.setDbFieldName(VC.REPLANTED_INCOME);
		dbf3.setDbFieldType(DbFieldType.NUMERIC);
		dbf3.setDbFieldSize(18);
		dbf3.setDbFieldScale(2);
		dbf3.setIsNull(true);
		dbf3.setIsUnique(false);
		dbf3.setSort_order(202);
		dbf3.setLabel_code("cld_crops_annual.replanted_income");
		dbf3.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":180,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		DbDataField[] dbTableFields = new DbDataField[3];
		dbTableFields[0] = dbf1;
		dbTableFields[1] = dbf2;
		dbTableFields[2] = dbf3;
		dbe.setDbTableFields(dbTableFields);
		return dbe;
	}

	public static DbDataTable createCLDCropsPerennial() {
		DbDataTable dbe = new DbDataTable();
		dbe.setDbTableName(VC.CLD_CROPS_PERENNIAL);
		dbe.setDbRepoName("{MASTER_REPO}");
		dbe.setDbSchema("{DEFAULT_SCHEMA}");
		dbe.setIsSystemTable(false);
		dbe.setIsRepoTable(false);
		dbe.setLabel_code("cld_crops_perennial.general");
		dbe.setUse_cache(false);

		// Column 1
		DbDataField dbf1 = new DbDataField();
		dbf1.setDbFieldName(VC.PKID);
		dbf1.setIsPrimaryKey(true);
		dbf1.setDbFieldType(DbFieldType.NUMERIC);
		dbf1.setDbFieldSize(18);
		dbf1.setDbFieldScale(0);
		dbf1.setIsNull(false);
		dbf1.setIsUnique(true);
		dbf1.setLabel_code("cld_crops_perennial.pkid");

		// Column 2
		DbDataField dbf2 = new DbDataField();
		dbf2.setDbFieldName(VC.YRS_UNTIL_PRODUCTIVE);
		dbf2.setDbFieldType(DbFieldType.NUMERIC);
		dbf2.setDbFieldSize(18);
		dbf2.setDbFieldScale(2);
		dbf2.setIsNull(true);
		dbf2.setIsUnique(false);
		dbf2.setLabel_code("cld_crops_perennial.yrs_until_productive");
		dbf2.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":180,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"uischema\":{\"ui:classNames\":\"destroyed-units\"},\"grouppath\":\"DISASTER_EFFECTS\"}}");

		// Column 3
		DbDataField dbf3 = new DbDataField();
		dbf3.setDbFieldName(VC.YRS_UNTIL_RECOVER);
		dbf3.setDbFieldType(DbFieldType.NUMERIC);
		dbf3.setDbFieldSize(18);
		dbf3.setDbFieldScale(2);
		dbf3.setIsNull(true);
		dbf3.setIsUnique(false);
		dbf3.setLabel_code("cld_crops_perennial.yrs_until_recover");
		dbf3.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":180,\"visible\":true,\"sortable\":true,\"resizable\":true,\"uischema\":{\"ui:classNames\":\"damaged-units\"},\"editable\":true,\"grouppath\":\"DISASTER_EFFECTS\"}}");

		// Column 4
		DbDataField dbf4 = new DbDataField();
		dbf4.setDbFieldName(VC.REPLANTING_COST);
		dbf4.setDbFieldType(DbFieldType.NUMERIC);
		dbf4.setDbFieldSize(18);
		dbf4.setDbFieldScale(2);
		dbf4.setIsNull(true);
		dbf4.setIsUnique(false);
		dbf4.setLabel_code("cld_crops_perennial.replanting_cost");
		dbf4.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":180,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		DbDataField[] dbTableFields = new DbDataField[3];
		dbTableFields[0] = dbf1;
		dbTableFields[1] = dbf2;
		dbTableFields[2] = dbf3;
		// dbTableFields[3] = dbf4;
		dbe.setDbTableFields(dbTableFields);
		return dbe;
	}

	public static DbDataTable createCLDLivestock() {
		DbDataTable dbe = new DbDataTable();
		dbe.setDbTableName(VC.CLD_LIVESTOCK);
		dbe.setDbRepoName("{MASTER_REPO}");
		dbe.setDbSchema("{DEFAULT_SCHEMA}");
		dbe.setIsSystemTable(false);
		dbe.setIsRepoTable(false);
		dbe.setLabel_code("cld_livestock.general");
		dbe.setUse_cache(false);

		// Column 1
		DbDataField dbf1 = new DbDataField();
		dbf1.setDbFieldName(VC.PKID);
		dbf1.setIsPrimaryKey(true);
		dbf1.setDbFieldType(DbFieldType.NUMERIC);
		dbf1.setDbFieldSize(18);
		dbf1.setDbFieldScale(0);
		dbf1.setIsNull(false);
		dbf1.setIsUnique(true);
		dbf1.setLabel_code("cld_livestock.pkid");

		// Column 2
		DbDataField dbf2 = new DbDataField();
		dbf2.setDbFieldName(VC.AVG_WEIGHT_DEAD);
		dbf2.setDbFieldType(DbFieldType.NUMERIC);
		dbf2.setDbFieldSize(18);
		dbf2.setDbFieldScale(2);
		dbf2.setIsNull(true);
		dbf2.setIsUnique(false);
		dbf2.setLabel_code("cld_livestock.avg_weight_dead");
		dbf2.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":230,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		DbDataField[] dbTableFields = new DbDataField[2];
		dbTableFields[0] = dbf1;
		dbTableFields[1] = dbf2;
		dbe.setDbTableFields(dbTableFields);
		return dbe;
	}

	public static DbDataTable createCLDFishery() {
		DbDataTable dbe = new DbDataTable();
		dbe.setDbTableName(VC.CLD_FISHERY);
		dbe.setDbRepoName("{MASTER_REPO}");
		dbe.setDbSchema("{DEFAULT_SCHEMA}");
		dbe.setIsSystemTable(false);
		dbe.setIsRepoTable(false);
		dbe.setLabel_code("cld_fishery.general");
		dbe.setUse_cache(false);

		// Column 1
		DbDataField dbf1 = new DbDataField();
		dbf1.setDbFieldName(VC.PKID);
		dbf1.setIsPrimaryKey(true);
		dbf1.setDbFieldType(DbFieldType.NUMERIC);
		dbf1.setDbFieldSize(18);
		dbf1.setDbFieldScale(0);
		dbf1.setIsNull(false);
		dbf1.setIsUnique(true);
		dbf1.setLabel_code("cld_fishery.pkid");

		// Column 2
		DbDataField dbf2 = new DbDataField();
		dbf2.setDbFieldName(VC.DAYS_REDUCED_CAPTURE);
		dbf2.setDbFieldType(DbFieldType.NUMERIC);
		dbf2.setDbFieldSize(18);
		dbf2.setDbFieldScale(2);
		dbf2.setIsNull(true);
		dbf2.setIsUnique(false);
		dbf2.setLabel_code("cld_fishery.days_reduced_capture");
		dbf2.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":230,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 3
		DbDataField dbf3 = new DbDataField();
		dbf3.setDbFieldName(VC.TIME_UNITS_FUTURE);
		dbf3.setDbFieldType(DbFieldType.NUMERIC);
		dbf3.setDbFieldSize(18);
		dbf3.setDbFieldScale(2);
		dbf3.setIsNull(true);
		dbf3.setIsUnique(false);
		dbf3.setLabel_code("cld_fishery.time_units_future");
		dbf3.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":230,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 4
		DbDataField dbf4 = new DbDataField();
		dbf4.setDbFieldName(VC.FUTURE_REDUCT_AVG);
		dbf4.setDbFieldType(DbFieldType.NUMERIC);
		dbf4.setDbFieldSize(18);
		dbf4.setDbFieldScale(2);
		dbf4.setIsNull(true);
		dbf4.setIsUnique(false);
		dbf4.setLabel_code("cld_fishery.future_reduct_avg");
		dbf4.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":230,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		DbDataField[] dbTableFields = new DbDataField[4];
		dbTableFields[0] = dbf1;
		dbTableFields[1] = dbf2;
		dbTableFields[2] = dbf3;
		dbTableFields[3] = dbf4;
		dbe.setDbTableFields(dbTableFields);
		return dbe;
	}

	public static DbDataTable createCLDAquaculture() {
		DbDataTable dbe = new DbDataTable();
		dbe.setDbTableName(VC.CLD_AQUACULTURE);
		dbe.setDbRepoName("{MASTER_REPO}");
		dbe.setDbSchema("{DEFAULT_SCHEMA}");
		dbe.setIsSystemTable(false);
		dbe.setIsRepoTable(false);
		dbe.setLabel_code("cld_aquaculture.general");
		dbe.setUse_cache(false);

		// Column 1
		DbDataField dbf1 = new DbDataField();
		dbf1.setDbFieldName(VC.PKID);
		dbf1.setIsPrimaryKey(true);
		dbf1.setDbFieldType(DbFieldType.NUMERIC);
		dbf1.setDbFieldSize(18);
		dbf1.setDbFieldScale(0);
		dbf1.setIsNull(false);
		dbf1.setIsUnique(true);
		dbf1.setLabel_code("cld_aquaculture.pkid");

		// Column 2
		DbDataField dbf2 = new DbDataField();
		dbf2.setDbFieldName(VC.BROODSTOCK_UNITS_LOST);
		dbf2.setDbFieldType(DbFieldType.NUMERIC);
		dbf2.setDbFieldSize(18);
		dbf2.setDbFieldScale(2);
		dbf2.setIsNull(true);
		dbf2.setIsUnique(false);
		dbf2.setLabel_code("cld_aquaculture.broodstock_units_lost");
		dbf2.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":230,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		DbDataField[] dbTableFields = new DbDataField[2];
		dbTableFields[0] = dbf1;
		dbTableFields[1] = dbf2;
		dbe.setDbTableFields(dbTableFields);
		return dbe;
	}

	public static DbDataTable createCLDForestry() {
		DbDataTable dbe = new DbDataTable();
		dbe.setDbTableName(VC.CLD_FORESTRY);
		dbe.setDbRepoName("{MASTER_REPO}");
		dbe.setDbSchema("{DEFAULT_SCHEMA}");
		dbe.setIsSystemTable(false);
		dbe.setIsRepoTable(false);
		dbe.setLabel_code("cld_forestry.general");
		dbe.setUse_cache(false);

		// Column 1
		DbDataField dbf1 = new DbDataField();
		dbf1.setDbFieldName(VC.PKID);
		dbf1.setIsPrimaryKey(true);
		dbf1.setDbFieldType(DbFieldType.NUMERIC);
		dbf1.setDbFieldSize(18);
		dbf1.setDbFieldScale(0);
		dbf1.setIsNull(false);
		dbf1.setIsUnique(true);
		dbf1.setLabel_code("cld_forestry.pkid");

		// Column 2
		DbDataField dbf2 = new DbDataField();
		dbf2.setDbFieldName(VC.DECREASE_SHARE);
		dbf2.setDbFieldType(DbFieldType.NUMERIC);
		dbf2.setDbFieldSize(18);
		dbf2.setDbFieldScale(2);
		dbf2.setIsNull(true);
		dbf2.setLabel_code("cld_forestry.decrease_share");
		dbf2.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":180,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 3
		DbDataField dbf3 = new DbDataField();
		dbf3.setDbFieldName(VC.REPLANTING_INDEX);
		dbf3.setDbFieldType(DbFieldType.NUMERIC);
		dbf3.setDbFieldSize(18);
		dbf3.setDbFieldScale(2);
		dbf3.setIsNull(true);
		dbf3.setLabel_code("cld_forestry.replanting_index");
		dbf3.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":180,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 4
		DbDataField dbf4 = new DbDataField();
		dbf4.setDbFieldName(VC.REPLANTING_INDEX_COST);
		dbf4.setDbFieldType(DbFieldType.NUMERIC);
		dbf4.setDbFieldSize(18);
		dbf4.setDbFieldScale(2);
		dbf4.setIsNull(true);
		dbf4.setLabel_code("cld_forestry.replanting_index_cost");
		dbf4.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":180,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 5
		DbDataField dbf5 = new DbDataField();
		dbf5.setDbFieldName(VC.HARVEST_VALUE);
		dbf5.setDbFieldType(DbFieldType.NUMERIC);
		dbf5.setDbFieldSize(18);
		dbf5.setDbFieldScale(2);
		dbf5.setIsNull(true);
		dbf5.setLabel_code("cld_forestry.harvest_value");
		dbf5.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":180,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 6
		DbDataField dbf6 = new DbDataField();
		dbf6.setDbFieldName(VC.YEARS_OF_REDUCTION);
		dbf6.setDbFieldType(DbFieldType.NUMERIC);
		dbf6.setDbFieldSize(18);
		dbf6.setDbFieldScale(2);
		dbf6.setIsNull(true);
		dbf6.setLabel_code("cld_forestry.years_of_reduction");
		dbf6.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":180,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		DbDataField[] dbTableFields = new DbDataField[6];
		dbTableFields[0] = dbf1;
		dbTableFields[1] = dbf2;
		dbTableFields[2] = dbf3;
		dbTableFields[3] = dbf4;
		dbTableFields[4] = dbf5;
		dbTableFields[5] = dbf6;
		dbe.setDbTableFields(dbTableFields);
		return dbe;
	}

	public static DbDataTable createCLDItems() {
		DbDataTable dbe = new DbDataTable();
		dbe.setDbTableName(VC.CLD_ITEMS);
		dbe.setDbRepoName("{MASTER_REPO}");
		dbe.setDbSchema("{DEFAULT_SCHEMA}");
		dbe.setIsSystemTable(false);
		dbe.setIsRepoTable(false);
		dbe.setLabel_code("cld_items.general");
		dbe.setUse_cache(false);

		// Column 1
		DbDataField dbf1 = new DbDataField();
		dbf1.setDbFieldName(VC.PKID);
		dbf1.setIsPrimaryKey(true);
		dbf1.setDbFieldType(DbFieldType.NUMERIC);
		dbf1.setDbFieldSize(18);
		dbf1.setDbFieldScale(0);
		dbf1.setIsNull(false);
		dbf1.setIsUnique(true);
		dbf1.setLabel_code("cld_items.pkid");

		// Column 2
		DbDataField dbf2 = new DbDataField();
		dbf2.setDbFieldName(VC.REPAIR_COST);
		dbf2.setDbFieldType(DbFieldType.NUMERIC);
		dbf2.setDbFieldSize(18);
		dbf2.setDbFieldScale(2);
		dbf2.setIsNull(true);
		dbf2.setIsUnique(false);
		dbf2.setLabel_code("cld_items.repair_cost");
		dbf2.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":230,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"uischema\":{\"ui:classNames\":\"damaged-units\"},\"grouppath\":\"PRICES_AND_COSTS\"}}");

		DbDataField[] dbTableFields = new DbDataField[2];
		dbTableFields[0] = dbf1;
		dbTableFields[1] = dbf2;
		dbe.setDbTableFields(dbTableFields);
		return dbe;
	}

	public static DbDataTable createClaimCalculation() {
		DbDataTable dbe = new DbDataTable();
		dbe.setDbTableName(VC.CLAIM_CALCULATION);
		dbe.setDbRepoName("{MASTER_REPO}");
		dbe.setDbSchema("{DEFAULT_SCHEMA}");
		dbe.setIsSystemTable(false);
		dbe.setIsRepoTable(false);
		dbe.setLabel_code("calculation.general");
		dbe.setUse_cache(false);

		// Column 1
		DbDataField dbf1 = new DbDataField();
		dbf1.setDbFieldName(VC.PKID);
		dbf1.setIsPrimaryKey(true);
		dbf1.setDbFieldType(DbFieldType.NUMERIC);
		dbf1.setDbFieldSize(18);
		dbf1.setDbFieldScale(0);
		dbf1.setIsNull(false);
		dbf1.setIsUnique(true);
		dbf1.setLabel_code("calculation.pkid");

		// Column 2
		DbDataField dbf2 = new DbDataField();
		dbf2.setDbFieldName(VC.CONVERTER_ID);
		dbf2.setDbFieldType(DbFieldType.NUMERIC);
		dbf2.setDbFieldSize(18);
		dbf2.setIsNull(true);
		dbf2.setIsUnique(false);
		dbf2.setLabel_code("calculation.unit_type_conv_id");
		dbf2.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":false,\"resizable\":false,\"editable\":false,\"uischema\":{\"ui:widget\":\"hidden\"}}}");

		// Column 3
		DbDataField dbf3 = new DbDataField();
		dbf3.setDbFieldName(VC.TYPE);
		dbf3.setDbFieldType(DbFieldType.NVARCHAR);
		dbf3.setDbFieldSize(10);
		dbf3.setCode_list_user_code(VC.CLAIM_CALCULATION_TYPE);
		dbf3.setIsNull(false);
		dbf3.setIsUnique(false);
		dbf3.setLabel_code("calculation.type");
		dbf3.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":false,\"resizable\":false,\"editable\":false,\"uischema\":{\"ui:widget\":\"hidden\"}}}");

		// Column 4
		DbDataField dbf4 = new DbDataField();
		dbf4.setDbFieldName(VC.CURRENCY);
		dbf4.setDbFieldType(DbFieldType.NVARCHAR);
		dbf4.setDbFieldSize(1);
		dbf4.setCode_list_user_code(VC.CURRENCY);
		dbf4.setIsNull(true);
		dbf4.setIsUnique(false);
		dbf4.setLabel_code("currency");
		dbf4.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"calculation.info\"}}");

		// Column 5
		DbDataField dbf5 = new DbDataField();
		dbf5.setDbFieldName(VC.DAMAGE);
		dbf5.setDbFieldType(DbFieldType.NUMERIC);
		dbf5.setDbFieldSize(18);
		dbf5.setDbFieldScale(2);
		dbf5.setIsNull(true);
		dbf5.setIsUnique(false);
		dbf5.setLabel_code("calculation.damage");
		dbf5.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"calculation.info\"}}");

		// Column 6
		DbDataField dbf6 = new DbDataField();
		dbf6.setDbFieldName(VC.LOSS);
		dbf6.setDbFieldType(DbFieldType.NUMERIC);
		dbf6.setDbFieldSize(18);
		dbf6.setDbFieldScale(2);
		dbf6.setIsNull(true);
		dbf6.setIsUnique(false);
		dbf6.setLabel_code("calculation.loss");
		dbf6.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"calculation.info\"}}");

		// Column 7
		DbDataField dbf7 = new DbDataField();
		dbf7.setDbFieldName(VC.TOTAL_COST);
		dbf7.setDbFieldType(DbFieldType.NUMERIC);
		dbf7.setDbFieldSize(18);
		dbf7.setDbFieldScale(2);
		dbf7.setIsNull(true);
		dbf7.setIsUnique(false);
		dbf7.setLabel_code("calculation.total_cost");
		dbf7.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"calculation.info\"}}");

		// Column 8
		DbDataField dbf8 = new DbDataField();
		dbf8.setDbFieldName(VC.NOTE);
		dbf8.setDbFieldType(DbFieldType.NVARCHAR);
		dbf8.setDbFieldSize(500);
		dbf8.setIsNull(true);
		dbf8.setIsUnique(false);
		dbf8.setLabel_code("calculation.note");
		dbf8.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":false,\"resizable\":true,\"editable\":true,\"grouppath\":\"calculation.note\", \"uischema\":{\"ui:widget\":\"textarea\"}}}");

		DbDataField[] dbTableFields = new DbDataField[8];
		dbTableFields[0] = dbf1;
		dbTableFields[1] = dbf2;
		dbTableFields[2] = dbf3;
		dbTableFields[3] = dbf4;
		dbTableFields[4] = dbf5;
		dbTableFields[5] = dbf6;
		dbTableFields[6] = dbf7;
		dbTableFields[7] = dbf8;
		dbe.setDbTableFields(dbTableFields);
		return dbe;
	}

	public static DbDataTable createUnitTypeConv() {
		DbDataTable dbe = new DbDataTable();
		dbe.setDbTableName(VC.UNIT_TYPE_CONV);
		dbe.setDbRepoName("{MASTER_REPO}");
		dbe.setDbSchema("{DEFAULT_SCHEMA}");
		dbe.setIsSystemTable(false);
		dbe.setIsRepoTable(false);
		dbe.setLabel_code("converter.general");
		dbe.setUse_cache(false);

		// Column 1
		DbDataField dbf1 = new DbDataField();
		dbf1.setDbFieldName(VC.PKID);
		dbf1.setIsPrimaryKey(true);
		dbf1.setDbFieldType(DbFieldType.NUMERIC);
		dbf1.setDbFieldSize(18);
		dbf1.setDbFieldScale(0);
		dbf1.setIsNull(false);
		dbf1.setIsUnique(true);
		dbf1.setLabel_code("converter.pkid");

		// Column 2
		DbDataField dbf2 = new DbDataField();
		dbf2.setDbFieldName(VC.CATEGORY);
		dbf2.setDbFieldType(DbFieldType.NVARCHAR);
		dbf2.setDbFieldSize(1);
		dbf2.setCode_list_user_code(VC.UNIT_CATEGORY);
		dbf2.setIsNull(false);
		dbf2.setIsUnique(false);
		dbf2.setLabel_code("unit.category");

		// Column 3
		DbDataField dbf3 = new DbDataField();
		dbf3.setDbFieldName(VC.UNIT_1);
		dbf3.setDbFieldType(DbFieldType.NVARCHAR);
		dbf3.setDbFieldSize(2);
		dbf3.setCode_list_user_code(VC.UNIT);
		dbf3.setIsNull(false);
		dbf3.setIsUnique(false);
		dbf3.setLabel_code("converter.unit_1");

		// Column 4
		DbDataField dbf4 = new DbDataField();
		dbf4.setDbFieldName(VC.UNIT_2);
		dbf4.setDbFieldType(DbFieldType.NVARCHAR);
		dbf4.setDbFieldSize(2);
		dbf4.setCode_list_user_code(VC.UNIT);
		dbf4.setIsNull(false);
		dbf4.setIsUnique(false);
		dbf4.setLabel_code("converter.unit_2");

		// Column 5
		DbDataField dbf5 = new DbDataField();
		dbf5.setDbFieldName(VC.CALC_OPERATOR);
		dbf5.setDbFieldType(DbFieldType.NVARCHAR);
		dbf5.setDbFieldSize(1);
		dbf5.setCode_list_user_code(VC.CALC_OPERATOR);
		dbf5.setIsNull(false);
		dbf5.setIsUnique(false);
		dbf5.setLabel_code("converter.calc_operator");

		// Column 6
		DbDataField dbf6 = new DbDataField();
		dbf6.setDbFieldName(VC.CALC_VALUE);
		dbf6.setDbFieldType(DbFieldType.NUMERIC);
		dbf6.setDbFieldSize(18);
		dbf6.setDbFieldScale(2);
		dbf6.setIsNull(false);
		dbf6.setIsUnique(false);
		dbf6.setLabel_code("converter.calc_value");

		DbDataField[] dbTableFields = new DbDataField[6];
		dbTableFields[0] = dbf1;
		dbTableFields[1] = dbf2;
		dbTableFields[2] = dbf3;
		dbTableFields[3] = dbf4;
		dbTableFields[4] = dbf5;
		dbTableFields[5] = dbf6;
		dbe.setDbTableFields(dbTableFields);
		return dbe;
	}

	public static DbDataTable createDisasterClaim() {
		DbDataTable dbe = new DbDataTable();
		dbe.setDbTableName(VC.DISASTER_CLAIM);
		dbe.setDbRepoName("{MASTER_REPO}");
		dbe.setDbSchema("{DEFAULT_SCHEMA}");
		dbe.setIsSystemTable(false);
		dbe.setIsRepoTable(false);
		dbe.setLabel_code("disaster_claim.general");
		dbe.setUse_cache(false);
		dbe.setParentName(VC.DISASTER);

		// Column 1
		DbDataField dbf1 = new DbDataField();
		dbf1.setDbFieldName(VC.PKID);
		dbf1.setIsPrimaryKey(true);
		dbf1.setDbFieldType(DbFieldType.NUMERIC);
		dbf1.setDbFieldSize(18);
		dbf1.setDbFieldScale(0);
		dbf1.setIsNull(false);
		dbf1.setIsUnique(true);
		dbf1.setLabel_code("disaster_claim.pkid");

		// Column 2
		DbDataField dbf2 = new DbDataField();
		dbf2.setDbFieldName(VC.DISASTER_CLAIM_ID);
		dbf2.setDbFieldType(DbFieldType.NVARCHAR);
		dbf2.setDbFieldSize(18);
		dbf2.setIsNull(true);
		dbf2.setIsUnique(true);
		dbf2.setLabel_code("disaster_claim.disaster_claim_id");
		dbf2.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"resizable\":true,\"editable\":false,\"uischema\":{\"ui:readonly\":true}}}");

		// Column 3
		DbDataField dbf3 = new DbDataField();
		dbf3.setDbFieldName(VC.DISASTER_ID);
		dbf3.setDbFieldType(DbFieldType.NUMERIC);
		dbf3.setDbFieldSize(18);
		dbf3.setIsNull(true);
		dbf3.setIsUnique(false);
		dbf3.setLabel_code("disaster_claim.disaster_id");
		dbf3.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":false,\"resizable\":false,\"editable\":false,\"uischema\":{\"ui:widget\":\"hidden\"}}}");

		// Column 4
		DbDataField dbf4 = new DbDataField();
		dbf4.setDbFieldName(VC.DISASTER_NAME);
		dbf4.setDbFieldType(DbFieldType.NVARCHAR);
		dbf4.setDbFieldSize(200);
		dbf4.setIsNull(true);
		dbf4.setIsUnique(false);
		dbf4.setLabel_code("disaster_claim.disaster_name");
		dbf4.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 5
		DbDataField dbf5 = new DbDataField();
		dbf5.setDbFieldName(VC.DT_RECEIVED);
		dbf5.setDbFieldType(DbFieldType.DATE);
		dbf5.setDbFieldSize(3);
		dbf5.setIsNull(false);
		dbf5.setIsUnique(false);
		dbf5.setLabel_code("disaster_claim.dt_received");
		dbf5.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"uischema\":{\"ui:widget\":\"CustomDateWithNowButton\"}}}");

		// Column 6
		DbDataField dbf6 = new DbDataField();
		dbf6.setDbFieldName(VC.LOCATION);
		dbf6.setDbFieldType(DbFieldType.NVARCHAR);
		dbf6.setDbFieldSize(200);
		dbf6.setIsNull(true);
		dbf6.setIsUnique(false);
		dbf6.setSort_order(220);
		dbf6.setLabel_code("disaster_claim.location");
		dbf6.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":220,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 7
		DbDataField dbf7 = new DbDataField();
		dbf7.setDbFieldName(VC.LOCATION_OBJ_ID);
		dbf7.setDbFieldType(DbFieldType.NUMERIC);
		dbf7.setDbFieldSize(18);
		dbf7.setIsNull(true);
		dbf7.setIsUnique(false);
		dbf7.setLabel_code("disaster_claim.location");
		dbf7.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":false,\"resizable\":false,\"editable\":false,\"uischema\":{\"ui:widget\":\"hidden\"}}}");

		// Column 8
		DbDataField dbf8 = new DbDataField();
		dbf8.setDbFieldName(VC.TARGET);
		dbf8.setDbFieldType(DbFieldType.NVARCHAR);
		dbf8.setDbFieldSize(6);
		dbf8.setCode_list_user_code(VC.TARGET);
		dbf8.setIsNull(false);
		dbf8.setIsUnique(false);
		dbf8.setLabel_code("target");
		dbf8.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"uischema\":{\"ui:widget\":\"hidden\"}}}");

		// Column 9
		DbDataField dbf9 = new DbDataField();
		dbf9.setDbFieldName(VC.NOTE);
		dbf9.setDbFieldType(DbFieldType.NVARCHAR);
		dbf9.setDbFieldSize(500);
		dbf9.setIsNull(true);
		dbf9.setIsUnique(false);
		dbf9.setLabel_code("disaster_claim.note");
		dbf9.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":false,\"resizable\":true,\"editable\":true,\"uischema\":{\"ui:widget\":\"textarea\"}}}");

		DbDataField[] dbTableFields = new DbDataField[9];
		dbTableFields[0] = dbf1;
		dbTableFields[1] = dbf2;
		dbTableFields[2] = dbf3;
		dbTableFields[3] = dbf4;
		dbTableFields[4] = dbf5;
		dbTableFields[5] = dbf6;
		dbTableFields[6] = dbf7;
		dbTableFields[7] = dbf8;
		dbTableFields[8] = dbf9;
		dbe.setDbTableFields(dbTableFields);
		return dbe;
	}

	public static DbDataTable createDisaster() {
		DbDataTable dbe = new DbDataTable();
		dbe.setDbTableName(VC.DISASTER);
		dbe.setDbRepoName("{MASTER_REPO}");
		dbe.setDbSchema("{DEFAULT_SCHEMA}");
		dbe.setIsSystemTable(false);
		dbe.setIsRepoTable(false);
		dbe.setLabel_code("disaster.general");
		dbe.setUse_cache(false);

		// Column 1
		DbDataField dbf1 = new DbDataField();
		dbf1.setDbFieldName(VC.PKID);
		dbf1.setIsPrimaryKey(true);
		dbf1.setDbFieldType(DbFieldType.NUMERIC);
		dbf1.setDbFieldSize(18);
		dbf1.setDbFieldScale(0);
		dbf1.setIsNull(false);
		dbf1.setIsUnique(true);
		dbf1.setLabel_code("disaster.pkid");

		// Column 2
		DbDataField dbf2 = new DbDataField();
		dbf2.setDbFieldName(VC.TYPE);
		dbf2.setDbFieldType(DbFieldType.NVARCHAR);
		dbf2.setCode_list_user_code(VC.DISASTER_MAINCLASS);
		dbf2.setDbFieldSize(200);
		dbf2.setIsNull(false);
		dbf2.setIsUnique(false);
		dbf2.setLabel_code("disaster.type");
		dbf2.setSort_order(205);
		dbf2.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"uischema\":{\"ui:readonly\":true,\"ui:widget\":\"DependencyDropdown\",\"parentCodeValue\":\"DISASTER_MAINCLASS\",\"codelistName\":\"DISASTER_MAINCLASS\",\"order\":0},\"editable\":true}}");

		// Column 3
		DbDataField dbf3 = new DbDataField();
		dbf3.setDbFieldName(VC.TYPE_CODELIST);
		dbf3.setDbFieldType(DbFieldType.NVARCHAR);
		dbf3.setDbFieldSize(10);
		dbf3.setCode_list_user_code(VC.SPECIFIC_DISASTER);
		dbf3.setIsNull(true);
		dbf3.setIsUnique(false);
		dbf3.setLabel_code("disaster.specific");
		dbf3.setSort_order(215);
		dbf3.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"resizable\":false,\"uischema\":{\"ui:widget\":\"hidden\",\"dependentOnField\":\"TYPE\",\"parentCodeValue\":\"SPECIFIC_DISASTER\",\"codelistName\":\"SPECIFIC_DISASTER\",\"order\":1},\"editable\":true}}");

		// Column 4
		DbDataField dbf4 = new DbDataField();
		dbf4.setDbFieldName(VC.NAME);
		dbf4.setDbFieldType(DbFieldType.NVARCHAR);
		dbf4.setDbFieldSize(200);
		dbf4.setIsNull(false);
		dbf4.setIsUnique(false);
		dbf4.setSort_order(220);
		dbf4.setLabel_code("disaster.name");
		dbf4.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 5
		DbDataField dbf5 = new DbDataField();
		dbf5.setDbFieldName(VC.DESCRIPTION);
		dbf5.setDbFieldType(DbFieldType.NVARCHAR);
		dbf5.setDbFieldSize(200);
		dbf5.setIsNull(true);
		dbf5.setIsUnique(false);
		dbf5.setSort_order(230);
		dbf5.setLabel_code("disaster.description");
		dbf5.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":false,\"resizable\":true,\"editable\":true,\"uischema\":{\"ui:widget\":\"textarea\"}}}");

		// Column 6
		DbDataField dbf6 = new DbDataField();
		dbf6.setDbFieldName(VC.DATE_FROM);
		dbf6.setDbFieldType(DbFieldType.DATE);
		dbf6.setDbFieldSize(3);
		dbf6.setIsNull(false);
		dbf6.setIsUnique(false);
		dbf6.setSort_order(221);
		dbf6.setLabel_code("disaster.date_from");
		dbf6.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"uischema\":{\"ui:widget\":\"CustomDateWithNowButton\"}}}");

		// Column 7
		DbDataField dbf7 = new DbDataField();
		dbf7.setDbFieldName(VC.DATE_TO);
		dbf7.setDbFieldType(DbFieldType.DATE);
		dbf7.setDbFieldSize(3);
		dbf7.setIsNull(false);
		dbf7.setIsUnique(false);
		dbf7.setSort_order(222);
		dbf7.setLabel_code("disaster.date_to");
		dbf7.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"uischema\":{\"ui:widget\":\"CustomDateWithNowButton\"}}}");

		// Column 8
		DbDataField dbf8 = new DbDataField();
		dbf8.setDbFieldName(VC.LOCATION);
		dbf8.setDbFieldType(DbFieldType.NVARCHAR);
		dbf8.setDbFieldSize(200);
		dbf8.setIsNull(true);
		dbf8.setIsUnique(false);
		dbf8.setSort_order(230);
		dbf8.setLabel_code("disaster.location");
		dbf8.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":220,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 9
		DbDataField dbf9 = new DbDataField();
		dbf9.setDbFieldName(VC.LOCATION_OBJ_ID);
		dbf9.setDbFieldType(DbFieldType.NUMERIC);
		dbf9.setDbFieldSize(18);
		dbf9.setIsNull(true);
		dbf9.setIsUnique(false);
		dbf9.setLabel_code("disaster.location");
		dbf9.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":false,\"resizable\":false,\"editable\":false,\"uischema\":{\"ui:widget\":\"hidden\"}}}");

		// Column 10
		DbDataField dbf10 = new DbDataField();
		dbf10.setDbFieldName(VC.DISASTER_CODE);
		dbf10.setDbFieldType(DbFieldType.NVARCHAR);
		dbf10.setDbFieldSize(50);
		dbf10.setIsUnique(true);
		dbf10.setSort_order(200);
		dbf10.setIndexName("DISASTER_CODE_IDX");
		dbf10.setLabel_code("disaster.disaster_code");
		dbf10.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":false,\"resizable\":false,\"editable\":false,\"uischema\":{\"ui:widget\":\"hidden\"}}}");

		// Column 12
		DbDataField dbf12 = new DbDataField();
		dbf12.setDbFieldName(VC.DISASTER_TYPE_ID);
		dbf12.setDbFieldType(DbFieldType.NUMERIC);
		dbf12.setDbFieldSize(18);
		dbf12.setIsNull(true);
		dbf12.setIsUnique(false);
		dbf12.setLabel_code("disaster.disaster_type_id");
		dbf12.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":false,\"resizable\":false,\"editable\":false,\"uischema\":{\"ui:widget\":\"hidden\"}}}");

		// Column 13
		DbDataField dbf13 = new DbDataField();
		dbf13.setDbFieldName(VC.YEAR);
		dbf13.setDbFieldType(DbFieldType.NVARCHAR);
		dbf13.setDbFieldSize(4);
		dbf13.setIsNull(true);
		dbf13.setIsUnique(false);
		dbf13.setLabel_code("disaster.year");
		dbf13.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":false,\"resizable\":false,\"editable\":false,\"uischema\":{\"ui:widget\":\"hidden\"}}}");

		// Column 14
		DbDataField dbf14 = new DbDataField();
		dbf14.setDbFieldName(VC.RADIUS);
		dbf14.setDbFieldType(DbFieldType.NUMERIC);
		dbf14.setDbFieldSize(18);
		dbf14.setDbFieldScale(2);
		dbf14.setIsNull(true);
		dbf14.setIsUnique(false);
		dbf14.setLabel_code("disaster.radius");
		dbf14.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":false,\"resizable\":false,\"editable\":false,\"uischema\":{\"ui:widget\":\"hidden\"}}}");

		// Column 15
		DbDataField dbf15 = new DbDataField();
		dbf15.setDbFieldName(VC.DATE_FROM_PHYS);
		dbf15.setDbFieldType(DbFieldType.DATE);
		dbf15.setDbFieldSize(3);
		dbf15.setSort_order(223);
		dbf15.setLabel_code("disaster.date_from_phys");
		dbf15.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"uischema\":{\"ui:widget\":\"CustomDateWithNowButton\"}}}");

		// Column 16
		DbDataField dbf16 = new DbDataField();
		dbf16.setDbFieldName(VC.DATE_TO_PHYS);
		dbf16.setDbFieldType(DbFieldType.DATE);
		dbf16.setDbFieldSize(3);
		dbf16.setSort_order(224);
		dbf16.setLabel_code("disaster.date_to_phys");
		dbf16.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"uischema\":{\"ui:widget\":\"CustomDateWithNowButton\"}}}");

		DbDataField[] dbTableFields = new DbDataField[15];
		dbTableFields[0] = dbf1;
		dbTableFields[1] = dbf2;
		dbTableFields[2] = dbf3;
		dbTableFields[3] = dbf4;
		dbTableFields[4] = dbf5;
		dbTableFields[5] = dbf6;
		dbTableFields[6] = dbf7;
		dbTableFields[7] = dbf8;
		dbTableFields[8] = dbf9;
		dbTableFields[9] = dbf10;
		dbTableFields[10] = dbf12;
		dbTableFields[11] = dbf13;
		dbTableFields[12] = dbf14;
		dbTableFields[13] = dbf15;
		dbTableFields[14] = dbf16;
		dbe.setDbTableFields(dbTableFields);
		return dbe;
	}

	public static DbDataTable createDisasterType() {
		DbDataTable dbe = new DbDataTable();
		dbe.setDbTableName(VC.DISASTER_TYPE);
		dbe.setDbRepoName("{MASTER_REPO}");
		dbe.setDbSchema("{DEFAULT_SCHEMA}");
		dbe.setIsSystemTable(false);
		dbe.setIsRepoTable(false);
		dbe.setLabel_code("disaster_type.general");
		dbe.setUse_cache(false);

		// Column 1
		DbDataField dbf1 = new DbDataField();
		dbf1.setDbFieldName(VC.PKID);
		dbf1.setIsPrimaryKey(true);
		dbf1.setDbFieldType(DbFieldType.NUMERIC);
		dbf1.setDbFieldSize(18);
		dbf1.setDbFieldScale(0);
		dbf1.setIsNull(false);
		dbf1.setIsUnique(true);
		dbf1.setLabel_code("disaster.pkid");

		// Column 2
		DbDataField dbf2 = new DbDataField();
		dbf2.setDbFieldName(VC.MAIN_CLASSIFICATION);
		dbf2.setDbFieldType(DbFieldType.NVARCHAR);
		dbf2.setDbFieldSize(2);
		dbf2.setCode_list_user_code(VC.DISASTER_MAINCLASS);
		dbf2.setIsNull(false);
		dbf2.setIsUnique(false);
		dbf2.setLabel_code("disaster_type.main_classification");
		dbf2.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"disaster_type.info\"}}");

		// Column 3
		DbDataField dbf3 = new DbDataField();
		dbf3.setDbFieldName(VC.MAIN_CLASSIFIC_NAME);
		dbf3.setDbFieldType(DbFieldType.NVARCHAR);
		dbf3.setDbFieldSize(200);
		dbf3.setIsNull(true);
		dbf3.setIsUnique(false);
		dbf3.setLabel_code("disaster_type.main_classification");
		dbf3.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":false,\"resizable\":false,\"editable\":false,\"uischema\":{\"ui:widget\":\"hidden\"}}}");

		// Column 4
		DbDataField dbf4 = new DbDataField();
		dbf4.setDbFieldName(VC.SPECIFIC_DISASTER);
		dbf4.setDbFieldType(DbFieldType.NVARCHAR);
		dbf4.setDbFieldSize(100);
		dbf4.setIsNull(false);
		dbf4.setIsUnique(false);
		dbf4.setCode_list_user_code(VC.SPECIFIC_DISASTER);
		dbf4.setLabel_code("disaster_type.specific_disaster");
		dbf4.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"disaster_type.info\"}}");

		// Column 5
		DbDataField dbf5 = new DbDataField();
		dbf5.setDbFieldName(VC.NOTE);
		dbf5.setDbFieldType(DbFieldType.NVARCHAR);
		dbf5.setDbFieldSize(500);
		dbf5.setIsNull(true);
		dbf5.setIsUnique(false);
		dbf5.setLabel_code("animal_income_details.note");
		dbf5.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":false,\"resizable\":true,\"editable\":true,\"grouppath\":\"animal_income_details.note\", \"uischema\":{\"ui:widget\":\"textarea\"}}}");

		DbDataField[] dbTableFields = new DbDataField[5];
		dbTableFields[0] = dbf1;
		dbTableFields[1] = dbf2;
		dbTableFields[2] = dbf3;
		dbTableFields[3] = dbf4;
		dbTableFields[4] = dbf5;
		dbe.setDbTableFields(dbTableFields);
		return dbe;
	}

	public static DbDataTable createLocation() {
		DbDataTable dbe = new DbDataTable();
		dbe.setDbTableName(VC.LOCATION);
		dbe.setDbRepoName("{MASTER_REPO}");
		dbe.setDbSchema("{DEFAULT_SCHEMA}");
		dbe.setIsSystemTable(false);
		dbe.setIsRepoTable(false);
		dbe.setLabel_code("location.general");
		dbe.setUse_cache(false);

		// Column 1
		DbDataField dbf1 = new DbDataField();
		dbf1.setDbFieldName(VC.PKID);
		dbf1.setIsPrimaryKey(true);
		dbf1.setDbFieldType(DbFieldType.NUMERIC);
		dbf1.setDbFieldSize(18);
		dbf1.setDbFieldScale(0);
		dbf1.setIsNull(false);
		dbf1.setIsUnique(true);
		dbf1.setLabel_code("location.pkid");

		// Column 2
		DbDataField dbf2 = new DbDataField();
		dbf2.setDbFieldName(VC.LEVEL);
		dbf2.setDbFieldType(DbFieldType.NVARCHAR);
		dbf2.setDbFieldSize(1);
		dbf2.setCode_list_user_code(VC.LEVEL_TERRITORY);
		dbf2.setIsNull(false);
		dbf2.setIsUnique(false);
		dbf2.setLabel_code("location.level");
		dbf2.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":false,\"resizable\":false,\"editable\":false,\"uischema\":{\"ui:widget\":\"hidden\"}}}");

		// Column 3
		DbDataField dbf3 = new DbDataField();
		dbf3.setDbFieldName(VC.LEVEL_1);
		dbf3.setDbFieldType(DbFieldType.NVARCHAR);
		dbf3.setDbFieldSize(2);
		dbf3.setCode_list_user_code(VC.STATE);
		dbf3.setIsNull(true);
		dbf3.setIsUnique(false);
		dbf3.setLabel_code("location.level_1");
		dbf3.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"resizable\":true,\"uischema\":{\"ui:widget\":\"DependencyDropdown\",\"parentCodeValue\":\"STATE\",\"codelistName\":\"STATE\",\"order\":0},\"editable\":true,\"grouppath\":\"location.info\"}}");

		// Column 4
		DbDataField dbf4 = new DbDataField();
		dbf4.setDbFieldName(VC.LEVEL_2);
		dbf4.setDbFieldType(DbFieldType.NVARCHAR);
		dbf4.setDbFieldSize(4);
		dbf4.setCode_list_user_code(VC.REGION);
		dbf4.setIsNull(true);
		dbf4.setIsUnique(false);
		dbf4.setLabel_code("location.level_2");
		dbf4.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"uischema\":{\"ui:widget\":\"hidden\",\"dependentOnField\":\"LEVEL_1\",\"parentCodeValue\":\"REGION\",\"codelistName\":\"REGION\",\"order\":1},\"editable\":true,\"grouppath\":\"location.info\"}}");

		// Column 5
		DbDataField dbf5 = new DbDataField();
		dbf5.setDbFieldName(VC.LEVEL_3);
		dbf5.setDbFieldType(DbFieldType.NVARCHAR);
		dbf5.setDbFieldSize(6);
		dbf5.setCode_list_user_code(VC.MUNICIPALITY);
		dbf5.setIsNull(true);
		dbf5.setIsUnique(false);
		dbf5.setLabel_code("location.level_3");
		dbf5.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"uischema\":{\"ui:widget\":\"hidden\",\"dependentOnField\":\"LEVEL_2\",\"parentCodeValue\":\"MUNICIPALITY\",\"codelistName\":\"MUNICIPALITY\",\"order\":2},\"editable\":true,\"grouppath\":\"location.info\"}}");

		// Column 6
		DbDataField dbf6 = new DbDataField();
		dbf6.setDbFieldName(VC.LEVEL_4);
		dbf6.setDbFieldType(DbFieldType.NVARCHAR);
		dbf6.setDbFieldSize(8);
		dbf6.setCode_list_user_code(VC.COMMUNITY);
		dbf6.setIsNull(true);
		dbf6.setIsUnique(false);
		dbf6.setLabel_code("location.level_4");
		dbf6.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"uischema\":{\"ui:widget\":\"hidden\",\"dependentOnField\":\"LEVEL_3\",\"parentCodeValue\":\"COMMUNITY\",\"codelistName\":\"COMMUNITY\",\"order\":3},\"editable\":true,\"grouppath\":\"location.info\"}}");

		// Column 7
		DbDataField dbf7 = new DbDataField();
		dbf7.setDbFieldName(VC.LEVEL_5);
		dbf7.setDbFieldType(DbFieldType.NVARCHAR);
		dbf7.setDbFieldSize(10);
		dbf7.setCode_list_user_code(VC.VILLAGE);
		dbf7.setIsNull(true);
		dbf7.setIsUnique(false);
		dbf7.setLabel_code("location.level_5");
		dbf7.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"uischema\":{\"ui:widget\":\"hidden\",\"dependentOnField\":\"LEVEL_4\",\"parentCodeValue\":\"VILLAGE\",\"codelistName\":\"VILLAGE\",\"order\":4},\"editable\":true,\"grouppath\":\"location.info\"}}");

		// Column 8
		DbDataField dbf8 = new DbDataField();
		dbf8.setDbFieldName(VC.LEVEL_6);
		dbf8.setDbFieldType(DbFieldType.NVARCHAR);
		dbf8.setDbFieldSize(12);
//		dbf8.setCode_list_user_code(VC.LOCATION_LEVEL_6);
		dbf8.setIsNull(true);
		dbf8.setIsUnique(false);
		dbf8.setLabel_code("location.level_6");
		dbf8.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"uischema\":{\"ui:widget\":\"hidden\",\"dependentOnField\":\"LEVEL_5\",\"parentCodeValue\":\"LOCATION_LEVEL_6\",\"codelistName\":\"LOCATION_LEVEL_6\",\"order\":5},\"editable\":true,\"grouppath\":\"location.info\"}}");

		// Column 9
		DbDataField dbf9 = new DbDataField();
		dbf9.setDbFieldName(VC.LATITUDE);
		dbf9.setDbFieldType(DbFieldType.NUMERIC);
		dbf9.setDbFieldSize(18);
		dbf9.setDbFieldScale(4);
		dbf9.setIsNull(true);
		dbf9.setIsUnique(false);
		dbf9.setLabel_code("location.latitude");
		dbf9.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":true,\"resizable\":false,\"editable\":false}}");

		// Column 10
		DbDataField dbf10 = new DbDataField();
		dbf10.setDbFieldName(VC.LONGITUDE);
		dbf10.setDbFieldType(DbFieldType.NUMERIC);
		dbf10.setDbFieldSize(18);
		dbf10.setDbFieldScale(4);
		dbf10.setIsNull(true);
		dbf10.setIsUnique(false);
		dbf10.setLabel_code("location.longitude");
		dbf10.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":true,\"resizable\":false,\"editable\":false}}");

		// Column 11
		DbDataField dbf11 = new DbDataField();
		dbf11.setDbFieldName(VC.EXTERNAL_ID);
		dbf11.setDbFieldType(DbFieldType.NUMERIC);
		dbf11.setDbFieldSize(18);
		dbf11.setDbFieldScale(4);
		dbf11.setIsNull(true);
		dbf11.setIsUnique(false);
		dbf11.setLabel_code("location.external_id");
		dbf11.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":true,\"resizable\":false,\"editable\":false}}");

		DbDataField[] dbTableFields = new DbDataField[11];
		dbTableFields[0] = dbf1;
		dbTableFields[1] = dbf2;
		dbTableFields[2] = dbf3;
		dbTableFields[3] = dbf4;
		dbTableFields[4] = dbf5;
		dbTableFields[5] = dbf6;
		dbTableFields[6] = dbf7;
		dbTableFields[7] = dbf8;
		dbTableFields[8] = dbf9;
		dbTableFields[9] = dbf10;
		dbTableFields[10] = dbf11;
		dbe.setDbTableFields(dbTableFields);
		return dbe;
	}

	public static DbDataTable createAnimalIncomeDetails() {
		DbDataTable dbe = new DbDataTable();
		dbe.setDbTableName(VC.ANIMAL_INCOME_DETAILS);
		dbe.setDbRepoName("{MASTER_REPO}");
		dbe.setDbSchema("{DEFAULT_SCHEMA}");
		dbe.setIsSystemTable(false);
		dbe.setIsRepoTable(false);
		dbe.setLabel_code("animal_income_details.general");
		dbe.setUse_cache(false);
		dbe.setParentName("ASSET_TYPE");

		// Column 1
		DbDataField dbf1 = new DbDataField();
		dbf1.setDbFieldName(VC.PKID);
		dbf1.setIsPrimaryKey(true);
		dbf1.setDbFieldType(DbFieldType.NUMERIC);
		dbf1.setDbFieldSize(18);
		dbf1.setDbFieldScale(0);
		dbf1.setIsNull(false);
		dbf1.setIsUnique(true);
		dbf1.setLabel_code("animal_income_details.pkid");

		// Column 2
		DbDataField dbf2 = new DbDataField();
		dbf2.setDbFieldName(VC.AVERAGE_WEIGHT);
		dbf2.setDbFieldType(DbFieldType.NUMERIC);
		dbf2.setDbFieldSize(18);
		dbf2.setDbFieldScale(2);
		dbf2.setIsNull(true);
		dbf2.setIsUnique(false);
		dbf2.setLabel_code("animal_income_details.average_weight");
		dbf2.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"animal_income_details.info\"}}");

		// Column 3
		DbDataField dbf3 = new DbDataField();
		dbf3.setDbFieldName(VC.LCU_MEAT);
		dbf3.setDbFieldType(DbFieldType.NUMERIC);
		dbf3.setDbFieldSize(18);
		dbf3.setDbFieldScale(2);
		dbf3.setIsNull(true);
		dbf3.setIsUnique(false);
		dbf3.setLabel_code("animal_income_details.lcu_meat");
		dbf3.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"animal_income_details.info\"}}");

		// Column 4
		DbDataField dbf4 = new DbDataField();
		dbf4.setDbFieldName(VC.LCU_MILK);
		dbf4.setDbFieldType(DbFieldType.NUMERIC);
		dbf4.setDbFieldSize(18);
		dbf4.setDbFieldScale(2);
		dbf4.setIsNull(true);
		dbf4.setIsUnique(false);
		dbf4.setLabel_code("animal_income_details.lcu_milk");
		dbf4.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"animal_income_details.info\"}}");

		// Column 5
		DbDataField dbf5 = new DbDataField();
		dbf5.setDbFieldName(VC.LCU_OTHER);
		dbf5.setDbFieldType(DbFieldType.NUMERIC);
		dbf5.setDbFieldSize(18);
		dbf5.setDbFieldScale(2);
		dbf5.setIsNull(true);
		dbf5.setIsUnique(false);
		dbf5.setLabel_code("animal_income_details.lcu_other");
		dbf5.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"animal_income_details.info\"}}");

		DbDataField[] dbTableFields = new DbDataField[5];
		dbTableFields[0] = dbf1;
		dbTableFields[1] = dbf2;
		dbTableFields[2] = dbf3;
		dbTableFields[3] = dbf4;
		dbTableFields[4] = dbf5;
		dbe.setDbTableFields(dbTableFields);
		return dbe;
	}

	public static DbDataTable createDAL() {
		DbDataTable dbe = new DbDataTable();
		dbe.setDbTableName(VC.DAL);
		dbe.setDbRepoName("{MASTER_REPO}");
		dbe.setDbSchema("{DEFAULT_SCHEMA}");
		dbe.setIsSystemTable(false);
		dbe.setIsRepoTable(false);
		dbe.setLabel_code("dal.general");
		dbe.setUse_cache(false);

		// Column 1
		DbDataField dbf1 = new DbDataField();
		dbf1.setDbFieldName(VC.PKID);
		dbf1.setIsPrimaryKey(true);
		dbf1.setDbFieldType(DbFieldType.NUMERIC);
		dbf1.setDbFieldSize(18);
		dbf1.setDbFieldScale(0);
		dbf1.setIsNull(false);
		dbf1.setIsUnique(true);
		dbf1.setLabel_code("dal.pkid");

		// Column 2
		DbDataField dbf2 = new DbDataField();
		dbf2.setDbFieldName(VC.DAL_BY);
		dbf2.setDbFieldType(DbFieldType.NVARCHAR);
		dbf2.setDbFieldSize(1);
		dbf2.setCode_list_user_code(VC.DAL_TARGET);
		dbf2.setIsNull(false);
		dbf2.setIsUnique(false);
		dbf2.setLabel_code("dal.target");
		dbf2.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":false,\"resizable\":false,\"editable\":false,\"uischema\":{\"ui:widget\":\"hidden\"}}}");

		// Column 3
		DbDataField dbf3 = new DbDataField();
		dbf3.setDbFieldName(VC.SUBSECTOR);
		dbf3.setDbFieldType(DbFieldType.NVARCHAR);
		dbf3.setDbFieldSize(1);
		dbf3.setCode_list_user_code(VC.SUBSECTOR_CODELIST);
		dbf3.setIsNull(true);
		dbf3.setIsUnique(false);
		dbf3.setLabel_code("dal.subsector");
		dbf3.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":130,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.info\"}}");

		// Column 4
		DbDataField dbf4 = new DbDataField();
		dbf4.setDbFieldName(VC.REGION);
		dbf4.setDbFieldType(DbFieldType.NVARCHAR);
		dbf4.setDbFieldSize(4);
		dbf4.setIsNull(true);
		dbf4.setIsUnique(false);
		dbf4.setLabel_code("region");
		dbf4.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.info\"}}");

		// Column 5
		DbDataField dbf5 = new DbDataField();
		dbf5.setDbFieldName(VC.DISASTER_ID);
		dbf5.setDbFieldType(DbFieldType.NUMERIC);
		dbf5.setDbFieldSize(18);
		dbf5.setIsNull(true);
		dbf5.setIsUnique(false);
		dbf5.setLabel_code("dal.disaster_id");
		dbf5.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":false,\"resizable\":false,\"editable\":false,\"uischema\":{\"ui:widget\":\"hidden\"}}}");

		// Column 6
		DbDataField dbf6 = new DbDataField();
		dbf6.setDbFieldName(VC.DISASTER_CLAIM_ID);
		dbf6.setDbFieldType(DbFieldType.NUMERIC);
		dbf6.setDbFieldSize(18);
		dbf6.setIsNull(true);
		dbf6.setIsUnique(false);
		dbf6.setLabel_code("dal.disaster_claim_id");
		dbf6.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":false,\"resizable\":false,\"editable\":false,\"uischema\":{\"ui:widget\":\"hidden\"}}}");

		// Column 7
		DbDataField dbf7 = new DbDataField();
		dbf7.setDbFieldName(VC.STORED_INP_DSTR);
		dbf7.setDbFieldType(DbFieldType.NUMERIC);
		dbf7.setDbFieldSize(18);
		dbf7.setDbFieldScale(2);
		dbf7.setIsNull(true);
		dbf7.setIsUnique(false);
		dbf7.setLabel_code("dal.stored_inp_dstr");
		dbf7.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 8
		DbDataField dbf8 = new DbDataField();
		dbf8.setDbFieldName(VC.LCU_STORED_INP_DSTR);
		dbf8.setDbFieldType(DbFieldType.NUMERIC);
		dbf8.setDbFieldSize(18);
		dbf8.setDbFieldScale(2);
		dbf8.setIsNull(true);
		dbf8.setIsUnique(false);
		dbf8.setLabel_code("dal.lcu_stored_inp_dstr");
		dbf8.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 9
		DbDataField dbf9 = new DbDataField();
		dbf9.setDbFieldName(VC.LCU_PRODUCTS_DSTR);
		dbf9.setDbFieldType(DbFieldType.NUMERIC);
		dbf9.setDbFieldSize(18);
		dbf9.setDbFieldScale(2);
		dbf9.setIsNull(true);
		dbf9.setIsUnique(false);
		dbf9.setLabel_code("dal.lcu_products_dstr");
		dbf9.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 10
		DbDataField dbf10 = new DbDataField();
		dbf10.setDbFieldName(VC.LCU_ASSETS_DAMAGE);
		dbf10.setDbFieldType(DbFieldType.NUMERIC);
		dbf10.setDbFieldSize(18);
		dbf10.setDbFieldScale(2);
		dbf10.setIsNull(true);
		dbf10.setIsUnique(false);
		dbf10.setLabel_code("dal.lcu_assets_damage");
		dbf10.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 11
		DbDataField dbf11 = new DbDataField();
		dbf11.setDbFieldName(VC.LCU_TOTAL_DAMAGE);
		dbf11.setDbFieldType(DbFieldType.NUMERIC);
		dbf11.setDbFieldSize(18);
		dbf11.setDbFieldScale(2);
		dbf11.setIsNull(true);
		dbf11.setIsUnique(false);
		dbf11.setLabel_code("dal.lcu_total_damage");
		dbf11.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.total\"}}");

		// Column 12
		DbDataField dbf12 = new DbDataField();
		dbf12.setDbFieldName(VC.LCU_PRODUCTION_LOSS);
		dbf12.setDbFieldType(DbFieldType.NUMERIC);
		dbf12.setDbFieldSize(18);
		dbf12.setDbFieldScale(2);
		dbf12.setIsNull(true);
		dbf12.setIsUnique(false);
		dbf12.setLabel_code("dal.lcu_production_loss");
		dbf12.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 13
		DbDataField dbf13 = new DbDataField();
		dbf13.setDbFieldName(VC.MAINTENANCE_PDC);
		dbf13.setDbFieldType(DbFieldType.NUMERIC);
		dbf13.setDbFieldSize(18);
		dbf13.setDbFieldScale(2);
		dbf13.setIsNull(true);
		dbf13.setIsUnique(false);
		dbf13.setLabel_code("dal.maintenance_pdc");
		dbf13.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 14
		DbDataField dbf14 = new DbDataField();
		dbf14.setDbFieldName(VC.LCU_TOTAL_LOSS);
		dbf14.setDbFieldType(DbFieldType.NUMERIC);
		dbf14.setDbFieldSize(18);
		dbf14.setDbFieldScale(2);
		dbf14.setIsNull(true);
		dbf14.setIsUnique(false);
		dbf14.setLabel_code("dal.lcu_total_loss");
		dbf14.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.total\"}}");

		// Column 15
		DbDataField dbf15 = new DbDataField();
		dbf15.setDbFieldName(VC.ASSET_CLAIM_ID);
		dbf15.setDbFieldType(DbFieldType.NUMERIC);
		dbf15.setDbFieldSize(18);
		dbf15.setIsNull(true);
		dbf15.setIsUnique(false);
		dbf15.setLabel_code("dal.asset_claim_id");
		dbf15.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":false,\"resizable\":false,\"editable\":false,\"uischema\":{\"ui:widget\":\"hidden\"}}}");

		DbDataField[] dbTableFields = new DbDataField[15];
		dbTableFields[0] = dbf1;
		dbTableFields[1] = dbf2;
		dbTableFields[2] = dbf3;
		dbTableFields[3] = dbf4;
		dbTableFields[4] = dbf5;
		dbTableFields[5] = dbf6;
		dbTableFields[6] = dbf7;
		dbTableFields[7] = dbf8;
		dbTableFields[8] = dbf9;
		dbTableFields[9] = dbf10;
		dbTableFields[10] = dbf11;
		dbTableFields[11] = dbf12;
		dbTableFields[12] = dbf13;
		dbTableFields[13] = dbf14;
		dbTableFields[14] = dbf15;
		dbe.setDbTableFields(dbTableFields);
		return dbe;
	}

	public static DbDataTable createDALCrops() {
		DbDataTable dbe = new DbDataTable();
		dbe.setDbTableName(VC.DAL_CROPS);
		dbe.setDbRepoName("{MASTER_REPO}");
		dbe.setDbSchema("{DEFAULT_SCHEMA}");
		dbe.setIsSystemTable(false);
		dbe.setIsRepoTable(false);
		dbe.setLabel_code("dal_crops.general");
		dbe.setUse_cache(false);

		// Column 1
		DbDataField dbf1 = new DbDataField();
		dbf1.setDbFieldName(VC.PKID);
		dbf1.setIsPrimaryKey(true);
		dbf1.setDbFieldType(DbFieldType.NUMERIC);
		dbf1.setDbFieldSize(18);
		dbf1.setDbFieldScale(0);
		dbf1.setIsNull(false);
		dbf1.setIsUnique(true);
		dbf1.setLabel_code("dal_crops.pkid");

		// Column 2
		DbDataField dbf2 = new DbDataField();
		dbf2.setDbFieldName(VC.SOD_CROPS);
		dbf2.setDbFieldType(DbFieldType.NUMERIC);
		dbf2.setDbFieldSize(18);
		dbf2.setDbFieldScale(2);
		dbf2.setIsNull(true);
		dbf2.setIsUnique(false);
		dbf2.setLabel_code("dal_crops.sod_crops");
		dbf2.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 3
		DbDataField dbf3 = new DbDataField();
		dbf3.setDbFieldName(VC.LCU_SOD_CROPS);
		dbf3.setDbFieldType(DbFieldType.NUMERIC);
		dbf3.setDbFieldSize(18);
		dbf3.setDbFieldScale(2);
		dbf3.setIsNull(true);
		dbf3.setIsUnique(false);
		dbf3.setLabel_code("dal_crops.lcu_sod_crops");
		dbf3.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 4
		DbDataField dbf4 = new DbDataField();
		dbf4.setDbFieldName(VC.REPLACEMENT_VALUE);
		dbf4.setDbFieldType(DbFieldType.NUMERIC);
		dbf4.setDbFieldSize(18);
		dbf4.setDbFieldScale(2);
		dbf4.setIsNull(true);
		dbf4.setIsUnique(false);
		dbf4.setLabel_code("dal_crops.replacement_value");
		dbf4.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":190,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 5
		DbDataField dbf5 = new DbDataField();
		dbf5.setDbFieldName(VC.SID_SEEDS);
		dbf5.setDbFieldType(DbFieldType.NUMERIC);
		dbf5.setDbFieldSize(18);
		dbf5.setDbFieldScale(2);
		dbf5.setIsNull(true);
		dbf5.setIsUnique(false);
		dbf5.setLabel_code("dal_crops.sid_seeds");
		dbf5.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 6
		DbDataField dbf6 = new DbDataField();
		dbf6.setDbFieldName(VC.SID_FERTILIZER);
		dbf6.setDbFieldType(DbFieldType.NUMERIC);
		dbf6.setDbFieldSize(18);
		dbf6.setDbFieldScale(2);
		dbf6.setIsNull(true);
		dbf6.setIsUnique(false);
		dbf6.setLabel_code("dal_crops.sid_fertilizer");
		dbf6.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 7
		DbDataField dbf7 = new DbDataField();
		dbf7.setDbFieldName(VC.SID_PESTICIDES);
		dbf7.setDbFieldType(DbFieldType.NUMERIC);
		dbf7.setDbFieldSize(18);
		dbf7.setDbFieldScale(2);
		dbf7.setIsNull(true);
		dbf7.setIsUnique(false);
		dbf7.setLabel_code("dal_crops.sid_pesticides");
		dbf7.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 8
		DbDataField dbf8 = new DbDataField();
		dbf8.setDbFieldName(VC.AREA_FULLY_DSTR);
		dbf8.setDbFieldType(DbFieldType.NUMERIC);
		dbf8.setDbFieldSize(18);
		dbf8.setDbFieldScale(2);
		dbf8.setIsNull(true);
		dbf8.setIsUnique(false);
		dbf8.setLabel_code("dal_crops.area_fully_str");
		dbf8.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 9
		DbDataField dbf9 = new DbDataField();
		dbf9.setDbFieldName(VC.AREA_PARTIALLY_DSTR);
		dbf9.setDbFieldType(DbFieldType.NUMERIC);
		dbf9.setDbFieldSize(18);
		dbf9.setDbFieldScale(2);
		dbf9.setIsNull(true);
		dbf9.setIsUnique(false);
		dbf9.setLabel_code("dal_crops.area_partially_dstr");
		dbf9.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 10
		DbDataField dbf10 = new DbDataField();
		dbf10.setDbFieldName(VC.YIELD_LOSS);
		dbf10.setDbFieldType(DbFieldType.NUMERIC);
		dbf10.setDbFieldSize(18);
		dbf10.setDbFieldScale(2);
		dbf10.setIsNull(true);
		dbf10.setIsUnique(false);
		dbf10.setLabel_code("dal_crops.yield_loss");
		dbf10.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 11
		DbDataField dbf11 = new DbDataField();
		dbf11.setDbFieldName(VC.TONE_LOSS_PRODUCTION);
		dbf11.setDbFieldType(DbFieldType.NUMERIC);
		dbf11.setDbFieldSize(18);
		dbf11.setDbFieldScale(2);
		dbf11.setIsNull(true);
		dbf11.setIsUnique(false);
		dbf11.setLabel_code("dal_crops.tone_loss_production");
		dbf11.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 12
		DbDataField dbf12 = new DbDataField();
		dbf12.setDbFieldName(VC.REPLANTING_COST);
		dbf12.setDbFieldType(DbFieldType.NUMERIC);
		dbf12.setDbFieldSize(18);
		dbf12.setDbFieldScale(2);
		dbf12.setIsNull(true);
		dbf12.setIsUnique(false);
		dbf12.setLabel_code("dal_crops.replanting_cost");
		dbf12.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		DbDataField[] dbTableFields = new DbDataField[12];
		dbTableFields[0] = dbf1;
		dbTableFields[1] = dbf2;
		dbTableFields[2] = dbf3;
		dbTableFields[3] = dbf4;
		dbTableFields[4] = dbf5;
		dbTableFields[5] = dbf6;
		dbTableFields[6] = dbf7;
		dbTableFields[7] = dbf8;
		dbTableFields[8] = dbf9;
		dbTableFields[9] = dbf10;
		dbTableFields[10] = dbf11;
		dbTableFields[11] = dbf12;
		dbe.setDbTableFields(dbTableFields);
		return dbe;
	}

	public static DbDataTable createDALLivestock() {
		DbDataTable dbe = new DbDataTable();
		dbe.setDbTableName(VC.DAL_LIVESTOCK);
		dbe.setDbRepoName("{MASTER_REPO}");
		dbe.setDbSchema("{DEFAULT_SCHEMA}");
		dbe.setIsSystemTable(false);
		dbe.setIsRepoTable(false);
		dbe.setLabel_code("dal_livestock.general");
		dbe.setUse_cache(false);

		// Column 1
		DbDataField dbf1 = new DbDataField();
		dbf1.setDbFieldName(VC.PKID);
		dbf1.setIsPrimaryKey(true);
		dbf1.setDbFieldType(DbFieldType.NUMERIC);
		dbf1.setDbFieldSize(18);
		dbf1.setDbFieldScale(0);
		dbf1.setIsNull(false);
		dbf1.setIsUnique(true);
		dbf1.setLabel_code("dal_livestock.pkid");

		// Column 2
		DbDataField dbf2 = new DbDataField();
		dbf2.setDbFieldName(VC.ANIMALS_KILLED);
		dbf2.setDbFieldType(DbFieldType.NUMERIC);
		dbf2.setDbFieldSize(18);
		dbf2.setDbFieldScale(2);
		dbf2.setIsNull(true);
		dbf2.setIsUnique(false);
		dbf2.setLabel_code("dal_livestock.animals_killed");
		dbf2.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 3
		DbDataField dbf3 = new DbDataField();
		dbf3.setDbFieldName(VC.AVERAGE_WEIGHT_DEAD);
		dbf3.setDbFieldType(DbFieldType.NUMERIC);
		dbf3.setDbFieldSize(18);
		dbf3.setDbFieldScale(2);
		dbf3.setIsNull(true);
		dbf3.setIsUnique(false);
		dbf3.setLabel_code("dal_livestock.average_weight_dead");
		dbf3.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 4
		DbDataField dbf4 = new DbDataField();
		dbf4.setDbFieldName(VC.LCU_ANIMALS_KILLED);
		dbf4.setDbFieldType(DbFieldType.NUMERIC);
		dbf4.setDbFieldSize(18);
		dbf4.setDbFieldScale(2);
		dbf4.setIsNull(true);
		dbf4.setIsUnique(false);
		dbf4.setLabel_code("dal_livestock.lcu_animals_killed");
		dbf4.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 5
		DbDataField dbf5 = new DbDataField();
		dbf5.setDbFieldName(VC.STORED_MEAT_DSTR);
		dbf5.setDbFieldType(DbFieldType.NUMERIC);
		dbf5.setDbFieldSize(18);
		dbf5.setDbFieldScale(2);
		dbf5.setIsNull(true);
		dbf5.setIsUnique(false);
		dbf5.setLabel_code("dal_livestock.stored_meat_dstr");
		dbf5.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 6
		DbDataField dbf6 = new DbDataField();
		dbf6.setDbFieldName(VC.STORED_MILK_DSTR);
		dbf6.setDbFieldType(DbFieldType.NUMERIC);
		dbf6.setDbFieldSize(18);
		dbf6.setDbFieldScale(2);
		dbf6.setIsNull(true);
		dbf6.setIsUnique(false);
		dbf6.setLabel_code("dal_livestock.stored_milk_dstr");
		dbf6.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 7
		DbDataField dbf7 = new DbDataField();
		dbf7.setDbFieldName(VC.OTHER_PRODUCTS_DSTR);
		dbf7.setDbFieldType(DbFieldType.NUMERIC);
		dbf7.setDbFieldSize(18);
		dbf7.setDbFieldScale(2);
		dbf7.setIsNull(true);
		dbf7.setIsUnique(false);
		dbf7.setLabel_code("dal_livestock.other_products_dstr");
		dbf7.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 8
		DbDataField dbf8 = new DbDataField();
		dbf8.setDbFieldName(VC.ANIMALS_INJURED);
		dbf8.setDbFieldType(DbFieldType.NUMERIC);
		dbf8.setDbFieldSize(18);
		dbf8.setDbFieldScale(2);
		dbf8.setIsNull(true);
		dbf8.setIsUnique(false);
		dbf8.setLabel_code("dal_livestock.animals_injured");
		dbf8.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 9
		DbDataField dbf9 = new DbDataField();
		dbf9.setDbFieldName(VC.MEAT_PRODUCTION_LOST);
		dbf9.setDbFieldType(DbFieldType.NUMERIC);
		dbf9.setDbFieldSize(18);
		dbf9.setDbFieldScale(2);
		dbf9.setIsNull(true);
		dbf9.setIsUnique(false);
		dbf9.setLabel_code("dal_livestock.meat_production_lost");
		dbf9.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 10
		DbDataField dbf10 = new DbDataField();
		dbf10.setDbFieldName(VC.MILK_PRODUCTION_LOST);
		dbf10.setDbFieldType(DbFieldType.NUMERIC);
		dbf10.setDbFieldSize(18);
		dbf10.setDbFieldScale(2);
		dbf10.setIsNull(true);
		dbf10.setIsUnique(false);
		dbf10.setLabel_code("dal_livestock.milk_production_lost");
		dbf10.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 11
		DbDataField dbf11 = new DbDataField();
		dbf11.setDbFieldName(VC.OTHER_PRODUCTS_LOST);
		dbf11.setDbFieldType(DbFieldType.NUMERIC);
		dbf11.setDbFieldSize(18);
		dbf11.setDbFieldScale(2);
		dbf11.setIsNull(true);
		dbf11.setIsUnique(false);
		dbf11.setLabel_code("dal_livestock.other_products_lost");
		dbf11.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		DbDataField[] dbTableFields = new DbDataField[11];
		dbTableFields[0] = dbf1;
		dbTableFields[1] = dbf2;
		dbTableFields[2] = dbf3;
		dbTableFields[3] = dbf4;
		dbTableFields[4] = dbf5;
		dbTableFields[5] = dbf6;
		dbTableFields[6] = dbf7;
		dbTableFields[7] = dbf8;
		dbTableFields[8] = dbf9;
		dbTableFields[9] = dbf10;
		dbTableFields[10] = dbf11;
		dbe.setDbTableFields(dbTableFields);
		return dbe;
	}

	public static DbDataTable createDALForestry() {
		DbDataTable dbe = new DbDataTable();
		dbe.setDbTableName(VC.DAL_FORESTRY);
		dbe.setDbRepoName("{MASTER_REPO}");
		dbe.setDbSchema("{DEFAULT_SCHEMA}");
		dbe.setIsSystemTable(false);
		dbe.setIsRepoTable(false);
		dbe.setLabel_code("dal_forestry.general");
		dbe.setUse_cache(false);

		// Column 1
		DbDataField dbf1 = new DbDataField();
		dbf1.setDbFieldName(VC.PKID);
		dbf1.setIsPrimaryKey(true);
		dbf1.setDbFieldType(DbFieldType.NUMERIC);
		dbf1.setDbFieldSize(18);
		dbf1.setDbFieldScale(0);
		dbf1.setIsNull(false);
		dbf1.setIsUnique(true);
		dbf1.setLabel_code("dal_forestry.pkid");

		// Column 2
		DbDataField dbf2 = new DbDataField();
		dbf2.setDbFieldName(VC.STORED_WOOD_DSTR);
		dbf2.setDbFieldType(DbFieldType.NUMERIC);
		dbf2.setDbFieldSize(18);
		dbf2.setDbFieldScale(2);
		dbf2.setIsNull(true);
		dbf2.setIsUnique(false);
		dbf2.setLabel_code("dal_forestry.stored_wood_dstr");
		dbf2.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 3
		DbDataField dbf3 = new DbDataField();
		dbf3.setDbFieldName(VC.OTHER_PRODUCTS_DSTR);
		dbf3.setDbFieldType(DbFieldType.NUMERIC);
		dbf3.setDbFieldSize(18);
		dbf3.setDbFieldScale(2);
		dbf3.setIsNull(true);
		dbf3.setIsUnique(false);
		dbf3.setLabel_code("dal_forestry.other_products_dstr");
		dbf3.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 4
		DbDataField dbf4 = new DbDataField();
		dbf4.setDbFieldName(VC.MASHINERY_DAMAGE);
		dbf4.setDbFieldType(DbFieldType.NUMERIC);
		dbf4.setDbFieldSize(18);
		dbf4.setDbFieldScale(2);
		dbf4.setIsNull(true);
		dbf4.setIsUnique(false);
		dbf4.setLabel_code("dal_forestry.mashinery_damage");
		dbf4.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 5
		DbDataField dbf5 = new DbDataField();
		dbf5.setDbFieldName(VC.REPLACEMENT_PRICE);
		dbf5.setDbFieldType(DbFieldType.NUMERIC);
		dbf5.setDbFieldSize(18);
		dbf5.setDbFieldScale(2);
		dbf5.setIsNull(true);
		dbf5.setIsUnique(false);
		dbf5.setLabel_code("dal_forestry.replacement_price");
		dbf5.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":190,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 6
		DbDataField dbf6 = new DbDataField();
		dbf6.setDbFieldName(VC.AREA_DSTR);
		dbf6.setDbFieldType(DbFieldType.NUMERIC);
		dbf6.setDbFieldSize(18);
		dbf6.setDbFieldScale(2);
		dbf6.setIsNull(true);
		dbf6.setIsUnique(false);
		dbf6.setLabel_code("dal_forestry.area_dstr");
		dbf6.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 7
		/*
		 * DbDataField dbf7 = new DbDataField();
		 * dbf7.setDbFieldName("AGE_OF_TIMBER_STAND");
		 * dbf7.setDbFieldType(DbFieldType.NUMERIC); dbf7.setDbFieldSize(18);
		 * dbf7.setDbFieldScale(2); dbf7.setIsNull(true); dbf7.setIsUnique(false);
		 * dbf7.setLabel_code("dal_forestry.age_of_timber_stand"); dbf7.setGui_metadata(
		 * "{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}"
		 * );
		 * 
		 * // Column 8 DbDataField dbf8 = new DbDataField();
		 * dbf8.setDbFieldName("TIMBER_VOLUME");
		 * dbf8.setDbFieldType(DbFieldType.NUMERIC); dbf8.setDbFieldSize(18);
		 * dbf8.setDbFieldScale(2); dbf8.setIsNull(true); dbf8.setIsUnique(false);
		 * dbf8.setLabel_code("dal_forestry.timber_volume"); dbf8.setGui_metadata(
		 * "{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}"
		 * );
		 */
		// Column 9
		DbDataField dbf9 = new DbDataField();
		dbf9.setDbFieldName(VC.PRODUCTION_LOSS);
		dbf9.setDbFieldType(DbFieldType.NUMERIC);
		dbf9.setDbFieldSize(18);
		dbf9.setDbFieldScale(2);
		dbf9.setIsNull(true);
		dbf9.setIsUnique(false);
		dbf9.setLabel_code("dal_forestry.production_loss");
		dbf9.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		DbDataField[] dbTableFields = new DbDataField[7];
		dbTableFields[0] = dbf1;
		dbTableFields[1] = dbf2;
		dbTableFields[2] = dbf3;
		dbTableFields[3] = dbf4;
		dbTableFields[4] = dbf5;
		dbTableFields[5] = dbf6;
		dbTableFields[6] = dbf9;
		dbe.setDbTableFields(dbTableFields);
		return dbe;
	}

	public static DbDataTable createDALFisheries() {
		DbDataTable dbe = new DbDataTable();
		dbe.setDbTableName(VC.DAL_FISHERIES);
		dbe.setDbRepoName("{MASTER_REPO}");
		dbe.setDbSchema("{DEFAULT_SCHEMA}");
		dbe.setIsSystemTable(false);
		dbe.setIsRepoTable(false);
		dbe.setLabel_code("dal_fisheries.general");
		dbe.setUse_cache(false);

		// Column 1
		DbDataField dbf1 = new DbDataField();
		dbf1.setDbFieldName(VC.PKID);
		dbf1.setIsPrimaryKey(true);
		dbf1.setDbFieldType(DbFieldType.NUMERIC);
		dbf1.setDbFieldSize(18);
		dbf1.setDbFieldScale(0);
		dbf1.setIsNull(false);
		dbf1.setIsUnique(true);
		dbf1.setLabel_code("dal_fisheries.pkid");

		// Column 2
		DbDataField dbf2 = new DbDataField();
		dbf2.setDbFieldName(VC.SD_FISH_AND_PRODUCTS);
		dbf2.setDbFieldType(DbFieldType.NUMERIC);
		dbf2.setDbFieldSize(18);
		dbf2.setDbFieldScale(2);
		dbf2.setIsNull(true);
		dbf2.setIsUnique(false);
		dbf2.setLabel_code("dal_fisheries.sd_fish_and_products");
		dbf2.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":200,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 3
		DbDataField dbf3 = new DbDataField();
		dbf3.setDbFieldName(VC.FSHNG_BOATS_DSTR_SSP);
		dbf3.setDbFieldType(DbFieldType.NUMERIC);
		dbf3.setDbFieldSize(18);
		dbf3.setDbFieldScale(2);
		dbf3.setIsNull(true);
		dbf3.setIsUnique(false);
		dbf3.setLabel_code("dal_fisheries.fshng_boats_dstr_ssp");
		dbf3.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":220,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 4
		DbDataField dbf4 = new DbDataField();
		dbf4.setDbFieldName(VC.FSHNG_BOATS_DSTR_LSP);
		dbf4.setDbFieldType(DbFieldType.NUMERIC);
		dbf4.setDbFieldSize(18);
		dbf4.setDbFieldScale(2);
		dbf4.setIsNull(true);
		dbf4.setIsUnique(false);
		dbf4.setLabel_code("dal_fisheries.fshng_boats_dstr_lsp");
		dbf4.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":220,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 5
		DbDataField dbf5 = new DbDataField();
		dbf5.setDbFieldName(VC.AVERAGE_DAILY_FCPB);
		dbf5.setDbFieldType(DbFieldType.NUMERIC);
		dbf5.setDbFieldSize(18);
		dbf5.setDbFieldScale(2);
		dbf5.setIsNull(true);
		dbf5.setIsUnique(false);
		dbf5.setLabel_code("dal_fisheries.average_daily_fcpb");
		dbf5.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":180,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 6
		DbDataField dbf6 = new DbDataField();
		dbf6.setDbFieldName(VC.DAYS_NO_EMBARKMENT);
		dbf6.setDbFieldType(DbFieldType.NUMERIC);
		dbf6.setDbFieldSize(18);
		dbf6.setDbFieldScale(2);
		dbf6.setIsNull(true);
		dbf6.setIsUnique(false);
		dbf6.setLabel_code("dal_fisheries.days_no_embarkment");
		dbf6.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 7
		DbDataField dbf7 = new DbDataField();
		dbf7.setDbFieldName(VC.TONE_PRODUCTION_LOSS);
		dbf7.setDbFieldType(DbFieldType.NUMERIC);
		dbf7.setDbFieldSize(18);
		dbf7.setDbFieldScale(2);
		dbf7.setIsNull(true);
		dbf7.setIsUnique(false);
		dbf7.setLabel_code("dal_fisheries.tone_production_loss");
		dbf7.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":150,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		DbDataField[] dbTableFields = new DbDataField[7];
		dbTableFields[0] = dbf1;
		dbTableFields[1] = dbf2;
		dbTableFields[2] = dbf3;
		dbTableFields[3] = dbf4;
		dbTableFields[4] = dbf5;
		dbTableFields[5] = dbf6;
		dbTableFields[6] = dbf7;
		dbe.setDbTableFields(dbTableFields);
		return dbe;
	}

	public static DbDataTable createDALAquaculture() {
		DbDataTable dbe = new DbDataTable();
		dbe.setDbTableName(VC.DAL_AQUACULTURE);
		dbe.setDbRepoName("{MASTER_REPO}");
		dbe.setDbSchema("{DEFAULT_SCHEMA}");
		dbe.setIsSystemTable(false);
		dbe.setIsRepoTable(false);
		dbe.setLabel_code("dal_aquaculture.general");
		dbe.setUse_cache(false);

		// Column 1
		DbDataField dbf1 = new DbDataField();
		dbf1.setDbFieldName(VC.PKID);
		dbf1.setIsPrimaryKey(true);
		dbf1.setDbFieldType(DbFieldType.NUMERIC);
		dbf1.setDbFieldSize(18);
		dbf1.setDbFieldScale(0);
		dbf1.setIsNull(false);
		dbf1.setIsUnique(true);
		dbf1.setLabel_code("dal_aquaculture.pkid");

		// Column 2
		DbDataField dbf2 = new DbDataField();
		dbf2.setDbFieldName(VC.SD_FISH_AND_PRODUCTS);
		dbf2.setDbFieldType(DbFieldType.NUMERIC);
		dbf2.setDbFieldSize(18);
		dbf2.setDbFieldScale(2);
		dbf2.setIsNull(true);
		dbf2.setIsUnique(false);
		dbf2.setLabel_code("dal_aquaculture.sd_fish_and_products");
		dbf2.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":200,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 3
		DbDataField dbf3 = new DbDataField();
		dbf3.setDbFieldName(VC.LPF_LB_PONDS);
		dbf3.setDbFieldType(DbFieldType.NUMERIC);
		dbf3.setDbFieldSize(18);
		dbf3.setDbFieldScale(2);
		dbf3.setIsNull(true);
		dbf3.setIsUnique(false);
		dbf3.setLabel_code("dal_aquaculture.lpf_lb_podns");
		dbf3.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":220,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 4
		DbDataField dbf4 = new DbDataField();
		dbf4.setDbFieldName(VC.LPF_LB_PENS_TANKS);
		dbf4.setDbFieldType(DbFieldType.NUMERIC);
		dbf4.setDbFieldSize(18);
		dbf4.setDbFieldScale(2);
		dbf4.setIsNull(true);
		dbf4.setIsUnique(false);
		dbf4.setLabel_code("dal_aquaculture.lpf_lb_pens_tanks");
		dbf4.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":220,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		// Column 5
		DbDataField dbf5 = new DbDataField();
		dbf5.setDbFieldName(VC.LPF_WS_CAGES_PENS);
		dbf5.setDbFieldType(DbFieldType.NUMERIC);
		dbf5.setDbFieldSize(18);
		dbf5.setDbFieldScale(2);
		dbf5.setIsNull(true);
		dbf5.setIsUnique(false);
		dbf5.setLabel_code("dal_aquaculture.lpf_wb_cages_pens");
		dbf5.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"width\":220,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true,\"grouppath\":\"dal.calc\"}}");

		DbDataField[] dbTableFields = new DbDataField[5];
		dbTableFields[0] = dbf1;
		dbTableFields[1] = dbf2;
		dbTableFields[2] = dbf3;
		dbTableFields[3] = dbf4;
		dbTableFields[4] = dbf5;
		dbe.setDbTableFields(dbTableFields);
		return dbe;
	}

	public static DbDataTable createCurrency() {
		DbDataTable dbe = new DbDataTable();
		dbe.setDbTableName(VC.CURRENCY);
		dbe.setDbRepoName("{MASTER_REPO}");
		dbe.setDbSchema("{DEFAULT_SCHEMA}");
		dbe.setIsSystemTable(false);
		dbe.setIsRepoTable(false);
		dbe.setLabel_code("currency.general");
		dbe.setUse_cache(false);

		// Column 1
		DbDataField dbf1 = new DbDataField();
		dbf1.setDbFieldName(VC.PKID);
		dbf1.setIsPrimaryKey(true);
		dbf1.setDbFieldType(DbFieldType.NUMERIC);
		dbf1.setDbFieldSize(18);
		dbf1.setDbFieldScale(0);
		dbf1.setIsNull(false);
		dbf1.setIsUnique(true);
		dbf1.setLabel_code("currency.pkid");

		// Column 2
		DbDataField dbf2 = new DbDataField();
		dbf2.setDbFieldName(VC.CURRENCY_CODE);
		dbf2.setDbFieldType(DbFieldType.NVARCHAR);
		dbf2.setDbFieldSize(50);
		dbf2.setCode_list_user_code(VC.CURRENCIES_UNIT);
		dbf2.setIsNull(false);
		dbf2.setIsUnique(false);
		dbf2.setLabel_code("currency.currency_code");
		dbf2.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 3
		DbDataField dbf3 = new DbDataField();
		dbf3.setDbFieldName(VC.REASON);
		dbf3.setDbFieldType(DbFieldType.NVARCHAR);
		dbf3.setDbFieldSize(500);
		dbf3.setIsNull(true);
		dbf3.setIsUnique(false);
		dbf3.setLabel_code("currency.reason");
		dbf3.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		DbDataField[] dbTableFields = new DbDataField[3];
		dbTableFields[0] = dbf1;
		dbTableFields[1] = dbf2;
		dbTableFields[2] = dbf3;
		dbe.setDbTableFields(dbTableFields);
		return dbe;
	}

	public static DbDataTable createDLIndicators() {
		DbDataTable dbe = new DbDataTable();
		dbe.setDbTableName(VC.DL_INDICATORS);
		dbe.setDbRepoName("{MASTER_REPO}");
		dbe.setDbSchema("{DEFAULT_SCHEMA}");
		dbe.setIsSystemTable(false);
		dbe.setIsRepoTable(false);
		dbe.setLabel_code("dl_indicators.general");
		dbe.setParentName(VC.DISASTER);
		dbe.setUse_cache(false);

		// Column 1
		DbDataField dbf1 = new DbDataField();
		dbf1.setDbFieldName(VC.PKID);
		dbf1.setIsPrimaryKey(true);
		dbf1.setDbFieldType(DbFieldType.NUMERIC);
		dbf1.setDbFieldSize(18);
		dbf1.setDbFieldScale(0);
		dbf1.setIsNull(false);
		dbf1.setIsUnique(true);
		dbf1.setLabel_code("dl_indicators.pkid");

		// Column 2
		DbDataField dbf2 = new DbDataField();
		dbf2.setDbFieldName(VC.CALC_DATE);
		dbf2.setDbFieldType(DbFieldType.TIMESTAMP);
		dbf2.setDbFieldSize(3);
		dbf2.setLabel_code("dl_indicators.calc_date");
		dbf2.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 3
		DbDataField dbf3 = new DbDataField();
		dbf3.setDbFieldName(VC.CALC_NUMBER);
		dbf3.setDbFieldType(DbFieldType.NUMERIC);
		dbf3.setDbFieldSize(18);
		dbf3.setUnique_constraint_name("UQ_CALC_SUB_CAT_IND");
		dbf3.setIsNull(false);
		dbf3.setLabel_code("dl_indicators.calc_number");
		dbf3.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 4
		DbDataField dbf4 = new DbDataField();
		dbf4.setDbFieldName(VC.SUBSECTOR);
		dbf4.setDbFieldType(DbFieldType.NVARCHAR);
		dbf4.setDbFieldSize(1);
		dbf4.setCode_list_user_code(VC.SUBSECTOR_CODELIST);
		dbf4.setIsNull(false);
		dbf4.setUnique_constraint_name("UQ_CALC_SUB_CAT_IND");
		dbf4.setLabel_code("dl_indicators.subsector");
		dbf4.setGui_metadata(
				"{\"react\":{\"filterable\":false,\"visible\":false,\"resizable\":false,\"editable\":false,\"uischema\":{\"ui:widget\":\"hidden\"}}}");

		// Column 5
		DbDataField dbf5 = new DbDataField();
		dbf5.setDbFieldName(VC.CATEGORY);
		dbf5.setDbFieldType(DbFieldType.NVARCHAR);
		dbf5.setDbFieldSize(10);
		dbf5.setUnique_constraint_name("UQ_CALC_SUB_CAT_IND");
		dbf5.setIsNull(false);
		dbf5.setLabel_code("dl_indicators.category");
		dbf5.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 6
		DbDataField dbf6 = new DbDataField();
		dbf6.setDbFieldName(VC.INDICATOR_CODE);
		dbf6.setDbFieldType(DbFieldType.NVARCHAR);
		dbf6.setDbFieldSize(10);
		dbf6.setCode_list_user_code(VC.INDICATOR);
		dbf6.setUnique_constraint_name("UQ_CALC_SUB_CAT_IND");
		dbf6.setIsNull(false);
		dbf6.setLabel_code("dl_indicators.indicator.code");
		dbf6.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 7
		DbDataField dbf7 = new DbDataField();
		dbf7.setDbFieldName(VC.VALUE);
		dbf7.setDbFieldType(DbFieldType.NUMERIC);
		dbf7.setDbFieldSize(18);
		dbf7.setDbFieldScale(2);
		dbf7.setLabel_code("dl_indicators.value");
		dbf7.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");
		;

		DbDataField[] dbTableFields = new DbDataField[7];
		dbTableFields[0] = dbf1;
		dbTableFields[1] = dbf2;
		dbTableFields[2] = dbf3;
		dbTableFields[3] = dbf4;
		dbTableFields[4] = dbf5;
		dbTableFields[5] = dbf6;
		dbTableFields[6] = dbf7;
		dbe.setDbTableFields(dbTableFields);
		return dbe;
	}

	public static DbDataTable createDLCummulative() {
		DbDataTable dbe = new DbDataTable();
		dbe.setDbTableName(VC.DL_CUMULATIVE);
		dbe.setDbRepoName("{MASTER_REPO}");
		dbe.setDbSchema("{DEFAULT_SCHEMA}");
		dbe.setIsSystemTable(false);
		dbe.setIsRepoTable(false);
		dbe.setLabel_code("dl_cumulative.general");
		dbe.setParentName(VC.DISASTER);
		dbe.setUse_cache(false);

		// Column 1
		DbDataField dbf1 = new DbDataField();
		dbf1.setDbFieldName(VC.PKID);
		dbf1.setIsPrimaryKey(true);
		dbf1.setDbFieldType(DbFieldType.NUMERIC);
		dbf1.setDbFieldSize(18);
		dbf1.setDbFieldScale(0);
		dbf1.setIsNull(false);
		dbf1.setIsUnique(true);
		dbf1.setLabel_code("dl_cumulative.pkid");

		// Column 2
		DbDataField dbf2 = new DbDataField();
		dbf2.setDbFieldName(VC.CROPS_D);
		dbf2.setDbFieldType(DbFieldType.NUMERIC);
		dbf2.setDbFieldSize(18);
		dbf2.setDbFieldScale(2);
		dbf2.setIsNull(true);
		dbf2.setLabel_code("dl_cumulative.crops_damage");
		dbf2.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 3
		DbDataField dbf3 = new DbDataField();
		dbf3.setDbFieldName(VC.CROPS_L);
		dbf3.setDbFieldType(DbFieldType.NUMERIC);
		dbf3.setDbFieldSize(18);
		dbf3.setDbFieldScale(2);
		dbf3.setIsNull(true);
		dbf3.setLabel_code("dl_cumulative.crops_loss");
		dbf3.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 4
		DbDataField dbf4 = new DbDataField();
		dbf4.setDbFieldName(VC.CROPS_T);
		dbf4.setDbFieldType(DbFieldType.NUMERIC);
		dbf4.setDbFieldSize(18);
		dbf4.setDbFieldScale(2);
		dbf4.setIsNull(true);
		dbf4.setLabel_code("dl_cumulative.crops_total");
		dbf4.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 5
		DbDataField dbf5 = new DbDataField();
		dbf5.setDbFieldName(VC.LIVESTOCK_D);
		dbf5.setDbFieldType(DbFieldType.NUMERIC);
		dbf5.setDbFieldSize(18);
		dbf5.setDbFieldScale(2);
		dbf5.setIsNull(true);
		dbf5.setLabel_code("dl_cumulative.livestock_damage");
		dbf5.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 6
		DbDataField dbf6 = new DbDataField();
		dbf6.setDbFieldName(VC.LIVESTOCK_L);
		dbf6.setDbFieldType(DbFieldType.NUMERIC);
		dbf6.setDbFieldSize(18);
		dbf6.setDbFieldScale(2);
		dbf6.setIsNull(true);
		dbf6.setLabel_code("dl_cumulative.livestock_loss");
		dbf6.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 7
		DbDataField dbf7 = new DbDataField();
		dbf7.setDbFieldName(VC.LIVESTOCK_T);
		dbf7.setDbFieldType(DbFieldType.NUMERIC);
		dbf7.setDbFieldSize(18);
		dbf7.setIsNull(true);
		dbf7.setDbFieldScale(2);
		dbf7.setLabel_code("dl_cumulative.livestock_total");
		dbf7.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 8
		DbDataField dbf8 = new DbDataField();
		dbf8.setDbFieldName(VC.AQUACULTURE_D);
		dbf8.setDbFieldType(DbFieldType.NUMERIC);
		dbf8.setDbFieldSize(18);
		dbf8.setIsNull(true);
		dbf8.setDbFieldScale(2);
		dbf8.setLabel_code("dl_cumulative.aquaculture_damage");
		dbf8.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 9
		DbDataField dbf9 = new DbDataField();
		dbf9.setDbFieldName(VC.AQUACULTURE_L);
		dbf9.setDbFieldType(DbFieldType.NUMERIC);
		dbf9.setDbFieldSize(18);
		dbf9.setIsNull(true);
		dbf9.setDbFieldScale(2);
		dbf9.setLabel_code("dl_cumulative.aquaculture_loss");
		dbf9.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 10
		DbDataField dbf10 = new DbDataField();
		dbf10.setDbFieldName(VC.AQUACULTURE_T);
		dbf10.setDbFieldType(DbFieldType.NUMERIC);
		dbf10.setDbFieldSize(18);
		dbf10.setIsNull(true);
		dbf10.setDbFieldScale(2);
		dbf10.setLabel_code("dl_cumulative.aquaculture_total");
		dbf10.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 11
		DbDataField dbf11 = new DbDataField();
		dbf11.setDbFieldName(VC.FORESTRY_D);
		dbf11.setDbFieldType(DbFieldType.NUMERIC);
		dbf11.setDbFieldSize(18);
		dbf11.setIsNull(true);
		dbf11.setDbFieldScale(2);
		dbf11.setLabel_code("dl_cumulative.forestry_damage");
		dbf11.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 12
		DbDataField dbf12 = new DbDataField();
		dbf12.setDbFieldName(VC.FORESTRY_L);
		dbf12.setDbFieldType(DbFieldType.NUMERIC);
		dbf12.setDbFieldSize(18);
		dbf12.setIsNull(true);
		dbf12.setDbFieldScale(2);
		dbf12.setLabel_code("dl_cumulative.forestry_loss");
		dbf12.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 13
		DbDataField dbf13 = new DbDataField();
		dbf13.setDbFieldName(VC.FORESTRY_T);
		dbf13.setDbFieldType(DbFieldType.NUMERIC);
		dbf13.setDbFieldSize(18);
		dbf13.setIsNull(true);
		dbf13.setDbFieldScale(2);
		dbf13.setLabel_code("dl_cumulative.forestry_total");
		dbf13.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 14
		DbDataField dbf14 = new DbDataField();
		dbf14.setDbFieldName(VC.ITEMS_D);
		dbf14.setDbFieldType(DbFieldType.NUMERIC);
		dbf14.setDbFieldSize(18);
		dbf14.setIsNull(true);
		dbf14.setDbFieldScale(2);
		dbf14.setLabel_code("dl_cumulative.items_damage");
		dbf14.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 15
		DbDataField dbf15 = new DbDataField();
		dbf15.setDbFieldName(VC.ITEMS_L);
		dbf15.setDbFieldType(DbFieldType.NUMERIC);
		dbf15.setDbFieldSize(18);
		dbf15.setIsNull(true);
		dbf15.setDbFieldScale(2);
		dbf15.setLabel_code("dl_cumulative.items_loss");
		dbf15.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 16
		DbDataField dbf16 = new DbDataField();
		dbf16.setDbFieldName(VC.ITEMS_T);
		dbf16.setDbFieldType(DbFieldType.NUMERIC);
		dbf16.setDbFieldSize(18);
		dbf16.setIsNull(true);
		dbf16.setDbFieldScale(2);
		dbf16.setLabel_code("dl_cumulative.items_total");
		dbf16.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 17
		DbDataField dbf17 = new DbDataField();
		dbf17.setDbFieldName(VC.TOTAL_DAMAGE);
		dbf17.setDbFieldType(DbFieldType.NUMERIC);
		dbf17.setDbFieldSize(18);
		dbf17.setIsNull(true);
		dbf17.setDbFieldScale(2);
		dbf17.setLabel_code("dl_cumulative.total_damage");
		dbf17.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		// Column 18
		DbDataField dbf18 = new DbDataField();
		dbf18.setDbFieldName(VC.TOTAL_LOSS);
		dbf18.setDbFieldType(DbFieldType.NUMERIC);
		dbf18.setDbFieldSize(18);
		dbf18.setIsNull(true);
		dbf18.setDbFieldScale(2);
		dbf18.setLabel_code("dl_cumulative.total_loss");
		dbf18.setGui_metadata(
				"{\"react\":{\"filterable\":true,\"visible\":true,\"sortable\":true,\"resizable\":true,\"editable\":true}}");

		DbDataField[] dbTableFields = new DbDataField[18];
		dbTableFields[0] = dbf1;
		dbTableFields[1] = dbf2;
		dbTableFields[2] = dbf3;
		dbTableFields[3] = dbf4;
		dbTableFields[4] = dbf5;
		dbTableFields[5] = dbf6;
		dbTableFields[6] = dbf7;
		dbTableFields[7] = dbf8;
		dbTableFields[8] = dbf9;
		dbTableFields[9] = dbf10;
		dbTableFields[10] = dbf11;
		dbTableFields[11] = dbf12;
		dbTableFields[12] = dbf13;
		dbTableFields[13] = dbf14;
		dbTableFields[14] = dbf15;
		dbTableFields[15] = dbf16;
		dbTableFields[16] = dbf17;
		dbTableFields[17] = dbf18;
		dbe.setDbTableFields(dbTableFields);
		return dbe;
	}

	@Override
	public ArrayList<DbDataTable> getCustomObjectTypes() {
		DbDataTable dbtt = null;
		ArrayList<DbDataTable> dbtList = new ArrayList<DbDataTable>();
		dbtt = createEntity();
		dbtList.add(addSortOrder(dbtt));
		dbtt = createDisaster();
		dbtList.add(addSortOrder(dbtt));
		dbtt = createDisasterClaim();
		dbtList.add(addSortOrder(dbtt));
		dbtt = createAssetType();
		dbtList.add(addSortOrder(dbtt));
		dbtt = createAssetClaim();
		dbtList.add(addSortOrder(dbtt));
		dbtt = createClaimCalculation();
		dbtList.add(addSortOrder(dbtt));
		dbtt = createUnitTypeConv();
		dbtList.add(addSortOrder(dbtt));
		dbtt = createAnimalIncomeDetails();
		dbtList.add(addSortOrder(dbtt));
		dbtt = createDAL();
		dbtList.add(addSortOrder(dbtt));
		dbtt = createDALCrops();
		dbtList.add(addSortOrder(dbtt));
		dbtt = createDALLivestock();
		dbtList.add(addSortOrder(dbtt));
		dbtt = createDALForestry();
		dbtList.add(addSortOrder(dbtt));
		dbtt = createDALFisheries();
		dbtList.add(addSortOrder(dbtt));
		dbtt = createDALAquaculture();
		dbtList.add(addSortOrder(dbtt));
		dbtt = createDisasterType();
		dbtList.add(addSortOrder(dbtt));
		dbtt = createLocation();
		dbtList.add(addSortOrder(dbtt));
		dbtt = createCLDBasic();
		dbtList.add(addSortOrder(dbtt));
		dbtt = createCLDCropsAnnual();
		dbtList.add(addSortOrder(dbtt));
		dbtt = createCLDCropsPerennial();
		dbtList.add(addSortOrder(dbtt));
		dbtt = createCLDLivestock();
		dbtList.add(addSortOrder(dbtt));
		dbtt = createCLDFishery();
		dbtList.add(addSortOrder(dbtt));
		dbtt = createCLDAquaculture();
		dbtList.add(addSortOrder(dbtt));
		dbtt = createCLDForestry();
		dbtList.add(addSortOrder(dbtt));
		dbtt = createCLDItems();
		dbtList.add(addSortOrder(dbtt));
		dbtt = createCurrency();
		dbtList.add(addSortOrder(dbtt));
		dbtt = createDLIndicators();
		dbtList.add(addSortOrder(dbtt));
		dbtt = createDLCummulative();
		dbtList.add(addSortOrder(dbtt));
		return dbtList;
	}

	public static DbDataObject createLinkDisasterClaimAndEntity() {
		DbDataObject dbLink = new DbDataObject();
		dbLink.setObjectType(svCONST.OBJECT_TYPE_LINK_TYPE);
		dbLink.setVal("LINK_TYPE", "ENTITY_DISASTER_CLAIM");
		dbLink.setVal("LINK_TYPE_DESCRIPTION", "Link between ENTITY and DISASTER_CLAIM");
		dbLink.setVal("LINK_OBJ_TYPE_1", ("ENTITY"));
		dbLink.setVal("LINK_OBJ_TYPE_2", ("DISASTER_CLAIM"));
		return dbLink;
	}

	public static DbDataObject createLinkDisasterClaimAndLocation() {
		DbDataObject dbLink = new DbDataObject();
		dbLink.setObjectType(svCONST.OBJECT_TYPE_LINK_TYPE);
		dbLink.setVal("LINK_TYPE", "LOCATION_DISASTER_CLAIM");
		dbLink.setVal("LINK_TYPE_DESCRIPTION", "Link between LOCATION and DISASTER_CLAIM");
		dbLink.setVal("LINK_OBJ_TYPE_1", ("LOCATION"));
		dbLink.setVal("LINK_OBJ_TYPE_2", ("DISASTER_CLAIM"));
		return dbLink;
	}

	// LINK_FILE
	public static DbDataObject createUserFileLink() {
		DbDataObject dbLink = new DbDataObject();
		dbLink.setObjectType(svCONST.OBJECT_TYPE_LINK_TYPE);
		dbLink.setVal(VC.LINK_TYPE, VC.LINK_FILE);
		dbLink.setVal(VC.LINK_TYPE_DESCRIPTION, "link between USER and FILE");
		dbLink.setVal(VC.LINK_OBJ_TYPE_1, svCONST.OBJECT_TYPE_USER);
		dbLink.setVal(VC.LINK_OBJ_TYPE_2, svCONST.OBJECT_TYPE_FILE);
		return dbLink;
	}

	@Override
	public ArrayList<DbDataObject> getCustomObjectInstances() {
		DbDataObject dbtt = null;
		ArrayList<DbDataObject> dbtList = new ArrayList<DbDataObject>();
		dbtt = DbInit.createLinkDisasterClaimAndEntity();
		dbtList.add((dbtt));
		dbtt = DbInit.createLinkDisasterClaimAndLocation();
		dbtList.add((dbtt));
		dbtt = DbInit.createUserFileLink();
		dbtList.add((dbtt));
		return dbtList;
	}

}