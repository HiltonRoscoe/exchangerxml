package com.cladonia.xngreditor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;

import javax.swing.table.DefaultTableModel;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * POI 6.0.0 still opens an .xls workbook through POIFSFileSystem and
 * reports cell types as CellType. The import dialog only reads .xls.
 */
class ImportUtilitiesTest {

	@Test
	@DisplayName("the resolved poi jar is 6.0.0")
	void loadsPoi600() {
		String location = HSSFWorkbook.class.getProtectionDomain().getCodeSource().getLocation().toString();
		assertTrue(location.contains("poi-6.0.0"), location);
	}

	@Test
	@DisplayName("an .xls sheet is imported as text and whole numbers")
	void importsXlsSheet() throws Exception {
		File xls = Files.createTempFile("import-utilities", ".xls").toFile();
		xls.deleteOnExit();
		try (HSSFWorkbook workbook = new HSSFWorkbook();
				FileOutputStream out = new FileOutputStream(xls)) {
			var sheet = workbook.createSheet("Orders");
			var header = sheet.createRow(0);
			header.createCell(0).setCellValue("name");
			header.createCell(1).setCellValue(12);
			var row = sheet.createRow(1);
			row.createCell(0).setCellValue("item");
			row.createCell(1).setCellValue(3.5);
			row.createCell(2).setCellValue(true);
			workbook.write(out);
		}

		String[] sheets = ImportUtilities.getWorkSheets(xls);
		assertEquals("- Please Select -", sheets[0]);
		assertEquals("Orders", sheets[1]);

		DefaultTableModel model = ImportUtilities.splitExcelFile(xls, 2, 1, false);
		assertEquals(2, model.getRowCount());
		assertEquals("name", model.getValueAt(0, 0));
		assertEquals("12", model.getValueAt(0, 1));
		assertEquals("item", model.getValueAt(1, 0));
		assertEquals("3.5", model.getValueAt(1, 1));
		assertEquals("true", model.getValueAt(1, 2));
	}
}
