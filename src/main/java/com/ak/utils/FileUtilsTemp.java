package com.ak.utils;

import java.io.File;
import java.io.IOException;
import java.util.List;

import org.apache.pdfbox.exceptions.COSVisitorException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileUtilsTemp {

	@SuppressWarnings("unchecked")
	public boolean addPage(String location, String autoFileNo, MultipartFile newPage, String district, String indexNo)
			throws IOException {
		String originalFilename = newPage.getOriginalFilename();
		int index = 0;
		try {
			index = Integer.parseInt(indexNo) - 1;
		} catch (NumberFormatException ex) {
			return false;
		}
		// check valid PDF or Not
		if (!originalFilename.contains(".pdf")) {
			return false;
		}

		// load new pages
		PDDocument newPDF = PDDocument.load(newPage.getInputStream());
		List<PDPage> newPDFPages = newPDF.getDocumentCatalog().getAllPages();

		// load old PDF
		PDDocument oldPDF = PDDocument.load(new File(location + "\\" + autoFileNo + ".pdf"));
		List<PDPage> pages = oldPDF.getDocumentCatalog().getAllPages();

		// check index valid or not
		if (pages.size() < index) {
			return false;
		}
		// merge all pages
		pages.addAll(index, newPDFPages);

		// create new PDF
		PDDocument document = new PDDocument();
		pages.forEach(e -> document.addPage(e));

		// save PDF
		try {
			document.save(new File(location + "\\" + autoFileNo + ".pdf"));
		} catch (COSVisitorException | IOException e1) {
			e1.printStackTrace();
			return false;
		}
		return true;
	}
}
