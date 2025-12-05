package configuration.installer;

import com.prtech.pdna.DbReader;
import com.prtech.pdna.VC;
import com.prtech.svarog.SvException;
import com.prtech.svarog.SvReader;
import com.prtech.svarog.SvSecurity;
import com.prtech.svarog.SvUtil;
import com.prtech.svarog.SvWriter;
import com.prtech.svarog.svCONST;
import com.prtech.svarog_common.DbDataArray;
import com.prtech.svarog_common.DbDataObject;

public class DisasterTypeInstaller {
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
		if (action.equals("SPECIFIC_DISASTER")) {
			if (installDisasterType(token, "SPECIFIC_DISASTER") != 0)
				System.exit(-2);
		} else
			System.out.println("SvarogImport is missing mandatory command line parameters");

	}

	public static long installDisasterType(String token, String codelistName) {
		String codeMainClass = "", codeSpecific = "", code = "";
		SvReader svr = null;
		SvWriter svw = null;
		DbReader dbr = null;
		try {
			svr = new SvReader(token);
			svr.setAutoCommit(false);
			svw = new SvWriter(svr);
			dbr = new DbReader();
			DbDataArray existingDisasterTypes = dbr.searchDbObjectsBySingleFilter(svCONST.OBJECT_TYPE_CODE,
					VC.PARENT_CODE_VALUE, codelistName, svr);
			Long objectTypeId = SvReader.getTypeIdByName(VC.DISASTER_TYPE);
			DbDataObject dbo = null;
			if (!existingDisasterTypes.isEmpty()) {
				for (DbDataObject tempDisasterType : existingDisasterTypes.getItems()) {
					code = tempDisasterType.getVal(VC.CODE_VALUE).toString();
					dbo = new DbDataObject();
					dbo.setObjectType(objectTypeId);
					switch (codelistName) {
					case "SPECIFIC_DISASTER":
						codeMainClass = code.substring(0, 1);
						codeSpecific = code.substring(0, 3);
						String mainClass = dbr.findLabelNameByCode(codeMainClass, "DISASTER_MAINCLASS", svr);
						String specificDisaster = dbr.findLabelNameByCode(codeSpecific, "SPECIFIC_DISASTER", svr);
						System.out.println(specificDisaster);
						dbo.setVal("MAIN_CLASSIFICATION", codeMainClass);
						dbo.setVal("SPECIFIC_DISASTER", codeSpecific);
						dbo.setVal("MAIN_CLASSIFIC_NAME", mainClass);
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