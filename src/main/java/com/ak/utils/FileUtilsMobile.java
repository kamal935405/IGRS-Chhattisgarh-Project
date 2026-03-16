package com.ak.utils;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;

import javax.imageio.ImageIO;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.springframework.stereotype.Service;

@Service
public class FileUtilsMobile {

	@SuppressWarnings("unchecked")
	public String viewFileInMobile(String fileId, String fileLocation, String webLocation)
			throws FileNotFoundException {

		File sourceFile = new File(fileLocation + fileId + ".pdf");
		int pageCount = 1;
		if (sourceFile.exists()) {
			try {
				PDDocument document = PDDocument.load(sourceFile);

				List<PDPage> allPages = document.getDocumentCatalog().getAllPages();

				// System.out.println("Total files to be converting -> " + numberOfPages);

				String fileExtension = "png";
				// int dpi = 300;

				for (int i = 0; i < allPages.size(); i++) {
					String imgPath = webLocation + "//" + fileId + "@" + pageCount + ".png";
					//System.out.println("Image created => " + imgPath);

					File outPutFile = new File(imgPath);
					BufferedImage bImage = allPages.get(i).convertToImage();
					ImageIO.write(bImage, fileExtension, outPutFile);

					pageCount++;
				}

			} catch (IOException e) {

				e.printStackTrace();
			}
		} else
			throw new FileNotFoundException(fileLocation + fileId + ".pdf");
		return String.valueOf(pageCount-1);
	}

}
