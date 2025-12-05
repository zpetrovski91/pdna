package com.prtech.pdna;

import java.io.File;
import java.io.OutputStream;
import java.sql.Connection;
import java.text.ParseException;
import java.util.HashMap;
import java.util.Properties;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.prtech.svarog.SvException;
import com.prtech.svarog.SvReader;
import com.prtech.svarog.svCONST;
import com.prtech.svarog_common.DbDataObject;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRExporter;
import net.sf.jasperreports.engine.JRExporterParameter;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.engine.export.JRPdfExporterParameter;
import net.sf.jasperreports.engine.export.JRXlsExporterParameter;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;

@SuppressWarnings("deprecation")
public class GeneratePdf {

	static final Logger log4j = LogManager.getLogger(GeneratePdf.class.getName());

	private GeneratePdf() {
	}

	public static Long executeReport(Properties rbConfig, String reportName, String docType, OutputStream outputStream,
			Connection conn, SvReader svr) {
		Long errorCode = svCONST.SUCCESS;
		File folder = null;
		HashMap<String, Object> hm = null;

		try {
			String path = rbConfig.getProperty(VC.printJrxmlPath);
			if (path == null) {
				log4j.error(
						"Reports path is not properly configured. Configure the print.jrxml_path variable in svarog.properties");
				return svCONST.GENERAL_ERROR;
			}
			folder = new File(path);
			File[] listOfJrxmls = folder.listFiles();

			if (listOfJrxmls == null) {
				log4j.error(
						"Reports path is not properly configured. Configure the print.jrxml_path variable in svarog.properties "
								+ "to point to an existing dir on your system where the svarog jrxmls can be found!");
				return svCONST.GENERAL_ERROR;
			}

			// Iterate all .jrxml files in PATH folder
			for (File file : listOfJrxmls) {
				if (file.isFile() && file.getName().endsWith("jrxml")) {
					// recompile only if .jasper doesn't exist, or the .jrxml
					// has
					// been modified or overwritten so we would need to
					// recompile
					// otherwise use the previous compilation
					File jrxml = new File(file.getAbsolutePath());
					String jasperFilePath = file.getAbsolutePath().replace(VC.JRXML_EXTENSION, VC.JASPER_EXTENSION);
					File jasper = new File(jasperFilePath);
					if (!jasper.exists() || jrxml.lastModified() > jasper.lastModified()) {
						// Recompiling
						log4j.trace("Recompiling jrxml... " + jrxml.getName());
						JasperCompileManager.compileReportToFile(file.getAbsolutePath(), jasperFilePath);
					}
				}
			}
			log4j.trace("Recompiling done!");
			String jasperFileName = path + VC.PATH_DELIMITER + reportName + VC.JASPER_EXTENSION;
			if (conn != null && conn.isClosed()) {
				log4j.error("Database connection is closed!");
			}

			switch (reportName) {
			case VC.dl_indicators:
			case VC.dependent_items:
				hm = setReportParametersforIndicatorsReport(reportName, rbConfig, path);
				break;
			case VC.sendai_wrapper:
			case VC.sendai_revised_main:
			case VC.sendai_all_perspectives:
			case VC.sendai_main_hazard:
			case VC.sendai_main_geography:
				hm = setReportParametersforSendaiWrapper(reportName, rbConfig, path, svr);
				break;
			case VC.entity_report_main:
				hm = setReportParametersForEntityReport(reportName, rbConfig, path);
				break;
			default:
				hm = setReportParameters(reportName, rbConfig, path);
				break;
			}

			JasperPrint jprint = (JasperPrint) JasperFillManager.fillReport(jasperFileName, hm, conn);

			if (docType.equals(VC.PDF)) {
				// Generate Jasper print
				generatePdf(reportName, jprint, outputStream);
			} else if (docType.equals(VC.XLS)) {
				generateExcel(jprint, outputStream);
			}
			errorCode = svCONST.SUCCESS;
		} catch (Exception e) {
			log4j.error("Generating " + docType + " failed!", e);
			errorCode = svCONST.GENERAL_ERROR;
		}
		return errorCode;
	}

	/**
	 * Method that generates PDF preview
	 * 
	 * @param reportName
	 * @param print
	 * @param out
	 * @throws JRException
	 */

	@SuppressWarnings("rawtypes")
	private static void generatePdf(String reportName, JasperPrint print, OutputStream out) throws JRException {
		JRExporter exporter = null;
		exporter = new JRPdfExporter();
		exporter.setParameter(JRPdfExporterParameter.METADATA_TITLE, reportName + VC.PDF_EXTENSION);
		exporter.setParameter(JRExporterParameter.JASPER_PRINT, print);
		exporter.setParameter(JRExporterParameter.OUTPUT_STREAM, out);
		exporter.exportReport();
	}

	/**
	 * Method that generates XLS preview
	 * 
	 * @param print
	 * @param out
	 * @throws JRException
	 */
	private static void generateExcel(JasperPrint print, OutputStream out) throws JRException {
		JRXlsxExporter exporter = new JRXlsxExporter();
		exporter.setParameter(JRXlsExporterParameter.IS_WHITE_PAGE_BACKGROUND, false);
		exporter.setParameter(JRXlsExporterParameter.IS_DETECT_CELL_TYPE, false);
		exporter.setParameter(JRXlsExporterParameter.JASPER_PRINT, print);
		exporter.setParameter(JRXlsExporterParameter.OUTPUT_STREAM, out);
		exporter.setParameter(JRXlsExporterParameter.IS_REMOVE_EMPTY_SPACE_BETWEEN_ROWS, true);
		exporter.setParameter(JRXlsExporterParameter.IS_ONE_PAGE_PER_SHEET, true);
		exporter.exportReport();
	}

	private static HashMap<String, Object> setReportParameters(String reportName, Properties rbConfig, String path)
			throws ParseException {

		HashMap<String, Object> hm = new HashMap<>();
		hm.put("path", path + VC.PATH_DELIMITER);

		if (rbConfig.containsKey(VC.claimId)) {
			String objectId = rbConfig.getProperty(VC.claimId);
			if (objectId == null && rbConfig.get(VC.claimId) != null) {
				objectId = rbConfig.get(VC.claimId).toString();
			}
			if (objectId != null) {
				hm.put(VC.claimId, Long.valueOf(objectId));
			}
		} else {
			String objectId = rbConfig.getProperty(VC.OBJECT_ID);
			if (objectId == null && rbConfig.get(VC.OBJECT_ID) != null) {
				objectId = rbConfig.get(VC.OBJECT_ID).toString();
			}
			if (objectId != null) {
				hm.put(VC.OBJECT_ID, Long.valueOf(objectId));
			}
		}

		return hm;
	}

	/**
	 * Method that sets report parameters for Indicators report
	 * 
	 * @param reportName
	 * @param rbConfig
	 * @param path
	 * @return
	 * @throws ParseException
	 */
	private static HashMap<String, Object> setReportParametersforIndicatorsReport(String reportName,
			Properties rbConfig, String path) throws ParseException {

		HashMap<String, Object> hm = new HashMap<>();
		hm.put("path", path + VC.PATH_DELIMITER);
		Long objectId = null;
		String localeCode = VC.EMPTY_STRING;
		String year = VC.EMPTY_STRING;
		String outputType = VC.EMPTY_STRING;
		Long disasterObjId = 0L;
		Long locationObjId = 0L;

		if (rbConfig.get(VC.OBJECT_ID) != null) {
			objectId = Long.parseLong(rbConfig.get(VC.OBJECT_ID).toString());
			hm.put(VC.OBJECT_ID, objectId);
		}
		if (rbConfig.get(VC.locale_code) != null) {
			localeCode = rbConfig.getProperty(VC.locale_code);
			hm.put(VC.locale_code, localeCode);
		}

		if (rbConfig.get(VC.year) != null) {
			year = rbConfig.getProperty(VC.year);
			hm.put(VC.year, year);
		}

		if (rbConfig.get(VC.output_type) != null) {
			outputType = rbConfig.getProperty(VC.output_type);
			hm.put(VC.output_type, outputType);
		}

		if (rbConfig.get(VC.disaster_obj_id) != null) {
			String disasterObjIdStr = rbConfig.getProperty(VC.disaster_obj_id);
			disasterObjId = Long.parseLong(disasterObjIdStr);
			hm.put(VC.disaster_obj_id, disasterObjId);
		}

		if (rbConfig.get(VC.location_obj_id) != null) {
			String locationObjIdStr = rbConfig.getProperty(VC.location_obj_id);
			locationObjId = Long.parseLong(locationObjIdStr);
			hm.put(VC.location_obj_id, locationObjId);
		}

		return hm;
	}

	/**
	 * Method that sets report parameters for sendai wrapper report
	 * 
	 * @param reportName
	 * @param rbConfig
	 * @param path
	 * @return
	 * @throws ParseException
	 * @throws SvException
	 */
	public static HashMap<String, Object> setReportParametersforSendaiWrapper(String reportName, Properties rbConfig,
			String path, SvReader svr) throws ParseException, SvException {
		HashMap<String, Object> hm = new HashMap<>();
		hm.put("path", path + VC.PATH_DELIMITER);
		Long objectId = null;
		String localeCode = VC.EMPTY_STRING;
		String year = VC.EMPTY_STRING;
		String outputType = VC.EMPTY_STRING;
		Long disasterObjId = 0L;

		if (rbConfig.get(VC.OBJECT_ID) != null) {
			objectId = Long.parseLong(rbConfig.get(VC.OBJECT_ID).toString());
			hm.put(VC.OBJECT_ID, objectId);
		}
		if (rbConfig.get(VC.locale_code) != null) {
			localeCode = rbConfig.getProperty(VC.locale_code);
			hm.put(VC.locale_code, localeCode);
		}

		if (rbConfig.get(VC.year) != null) {
			year = rbConfig.getProperty(VC.year);
			hm.put(VC.year, year);
		}

		if (rbConfig.get(VC.output_type) != null) {
			outputType = rbConfig.getProperty(VC.output_type);
			hm.put(VC.output_type, outputType);
		}

		if (rbConfig.get(VC.disaster_obj_id) != null) {
			String disasterObjIdStr = rbConfig.getProperty(VC.disaster_obj_id);
			disasterObjId = Long.parseLong(disasterObjIdStr);
			hm.put(VC.disaster_obj_id, disasterObjId);
		}

		if (rbConfig.get(VC.location_obj_id) != null) {
			String locationObjIdStr = rbConfig.getProperty(VC.location_obj_id);
			if (!locationObjIdStr.equals("0")) {
				DbDataObject location = svr.getObjectById(Long.parseLong(locationObjIdStr),
						SvReader.getTypeIdByName(VC.LOCATION), null);
				String locationLevel = location.getVal(VC.LEVEL).toString();
				String codeItemValue = location.getVal(VC.LEVEL + "_" + locationLevel).toString();
				hm.put(VC.location, codeItemValue + VC.PERCENT_OPERATOR);
			} else {
				hm.put(VC.location, "0");
			}
		}

		return hm;
	}

	private static HashMap<String, Object> setReportParametersForEntityReport(String reportName, Properties rbConfig,
			String path) {
		String localeCode = VC.EMPTY_STRING;
		String outputType = VC.EMPTY_STRING;
		String entityType = VC.EMPTY_STRING;
		HashMap<String, Object> hm = new HashMap<>();
		hm.put("path", path + VC.PATH_DELIMITER);

		if (rbConfig.get(VC.locale_code) != null) {
			localeCode = rbConfig.getProperty(VC.locale_code);
			hm.put(VC.locale_code, localeCode);
		}

		if (rbConfig.get(VC.output_type) != null) {
			outputType = rbConfig.getProperty(VC.output_type);
			hm.put(VC.output_type, outputType);
		}

		if (rbConfig.get(VC.entitytype) != null) {
			entityType = rbConfig.getProperty(VC.entitytype);
			hm.put(VC.entitytype, entityType);
		}

		return hm;
	}
}
