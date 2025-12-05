package configuration.installer;

import com.prtech.pdna.VC;
import com.prtech.svarog.SvException;
import com.prtech.svarog.SvReader;
import com.prtech.svarog.SvSecurity;
import com.prtech.svarog.SvUtil;
import com.prtech.svarog.SvWriter;
import com.prtech.svarog.svCONST;
import com.prtech.svarog_common.DbDataArray;
import com.prtech.svarog_common.DbDataObject;
import com.prtech.svarog_common.DbSearchCriterion;
import com.prtech.svarog_common.DbSearchExpression;
import com.prtech.svarog_common.DbSearchCriterion.DbCompareOperand;

public class VillageInstaller {
	static SvSecurity svSec;
	static String[] errMsg = new String[1];

	@SuppressWarnings("deprecation")
	public static void main(String[] args) throws SvException {
		if (args.length != 3) {
			System.out.println("SvarogImport is missing mandatory command line parameters");
			System.exit(-2);
		}
		svSec = new SvSecurity();
		String token = svSec.logon(args[1].toUpperCase(), SvUtil.getMD5(args[2]));
		if (token == null || errMsg[0] != null) {
			System.out.println("Logon successful. Username and Password are valid.");
			System.exit(-2);
		}
		String action = args[0];
		switch (action) {
		case VC.STATE:
			installVillage(token, VC.STATE);
			break;
		case VC.REGION:
			installVillage(token, VC.REGION);
			break;
		case VC.MUNICIPALITY:
			installVillage(token, VC.MUNICIPALITY);
			break;
		case VC.COMMUNITY:
			installVillage(token, VC.COMMUNITY);
			break;
		case VC.VILLAGE:
			installVillage(token, VC.VILLAGE);
			break;
		default:
			System.out.println("SvarogImport is missing mandatory command line parameters");
			break;

		}
	}

	public static long installVillage(String token, String areaLevel) {
		String reg = "", mun = "", com = "", code = "", sta = "", vil = "";
		SvReader svr = null;
		SvWriter svw = null;
		try {
			svr = new SvReader(token);
			svr.setAutoCommit(false);
			svw = new SvWriter(svr);

			DbSearchCriterion cr1 = new DbSearchCriterion("PARENT_CODE_VALUE", DbCompareOperand.EQUAL, areaLevel);
			DbSearchExpression expr = new DbSearchExpression();
			expr.addDbSearchItem(cr1);

			DbDataArray arrArea = svr.getObjects(expr, svCONST.OBJECT_TYPE_CODE, null, 0, 0);

			Long objectTypeId = SvReader.getTypeIdByName("AREA_LOCATION");
			DbDataObject dbo = null;

			if (arrArea.size() > 0) {
				for (DbDataObject obj : arrArea.getItems()) {
					code = obj.getVal("CODE_VALUE").toString();
					dbo = new DbDataObject();
					dbo.setObjectType(objectTypeId);
					switch (areaLevel) {
					case "STATE":
						sta = code.substring(0, 2);
						dbo.setVal("STATE", sta);
						dbo.setVal("TYPE", "1");
						break;
					case "REGION":
						sta = code.substring(0, 2);
						reg = code.substring(0, 4);
						dbo.setVal("STATE", sta);
						dbo.setVal("REGION", reg);
						dbo.setVal("TYPE", "2");
						break;
					case "MUNICIPALITY":
						sta = code.substring(0, 2);
						reg = code.substring(0, 4);
						mun = code.substring(0, 6);
						dbo.setVal("STATE", sta);
						dbo.setVal("REGION", reg);
						dbo.setVal("MUNICIPALITY", mun);
						dbo.setVal("TYPE", "3");
						break;
					case "COMMUNITY":
						sta = code.substring(0, 2);
						reg = code.substring(0, 4);
						mun = code.substring(0, 6);
						com = code.substring(0, 8);
						dbo.setVal("STATE", sta);
						dbo.setVal("REGION", reg);
						dbo.setVal("MUNICIPALITY", mun);
						dbo.setVal("COMMUNITY", com);
						dbo.setVal("TYPE", "4");
						break;
					case "VILLAGE":
						sta = code.substring(0, 2);
						reg = code.substring(0, 4);
						mun = code.substring(0, 6);
						com = code.substring(0, 8);
						vil = code.substring(0, 10);
						dbo.setVal("STATE", sta);
						dbo.setVal("REGION", reg);
						dbo.setVal("MUNICIPALITY", mun);
						dbo.setVal("COMMUNITY", com);
						dbo.setVal("VILLAGE", vil);
						dbo.setVal("TYPE", "5");
						break;
					default:
						break;
					}
					svw.saveObject(dbo);
					svw.dbCommit();
				}

			}
		} catch (Exception e1) {
			e1.printStackTrace();
		}
		return 0L;
	}
}