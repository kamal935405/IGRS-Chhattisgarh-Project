package com.ak.controllers;

import java.io.File;
import java.io.IOException;

import org.apache.pdfbox.exceptions.COSVisitorException;
import org.apache.pdfbox.exceptions.CryptographyException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.AccessPermission;
import org.apache.pdfbox.pdmodel.encryption.BadSecurityHandlerException;
import org.apache.pdfbox.pdmodel.encryption.StandardProtectionPolicy;
import org.springframework.stereotype.Controller;

@Controller
public class PdfPasswordProtected {

	
	@SuppressWarnings("deprecation")
	public void passwordProtected() throws IOException, BadSecurityHandlerException, COSVisitorException, CryptographyException {
		// step 1. Loading the pdf file (path)
	    File f = new File("D:\\demo.pdf");
	    PDDocument pdd = PDDocument.load(f);
	    
	    // step 2.Creating instance of AccessPermission
	    // class
	    AccessPermission ap = new AccessPermission();

	    // step 3. Creating instance of
	    // StandardProtectionPolicy
	    StandardProtectionPolicy stpp = new StandardProtectionPolicy("abcd", "28061996", ap);
	      
	    // setting permission to pdf 
	    ap.setCanModify(false);
	    ap.setCanExtractContent(false);
	    ap.setCanPrint(false);
	    ap.setCanPrintDegraded(false);
	    ap.setCanAssembleDocument(false);
	    ap.setCanFillInForm(false);
	    ap.setReadOnly();
	    ap.setCanModifyAnnotations(false);
	    ap.setCanModify(false);
	    

	 // step 4. Setting the length of Encryption key
	    stpp.setEncryptionKeyLength(128);
	    
	    // step 5. Setting the permission
	    stpp.setPermissions(ap);

	    // step 6. Protecting the PDF file
	    pdd.protect(stpp);

	    // step 7. Saving and closing the PDF Document (Destination)
	    pdd.save("D:\\demoPasswordProtected.pdf");
	    pdd.close();

	    System.out.println("PDF Encrypted successfully...");
	    
	}

}
