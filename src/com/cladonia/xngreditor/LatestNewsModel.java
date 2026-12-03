/*
 * $Id: LatestNewsModel.java,v 1.0 5 Jun 2007 09:54:16 Administrator Exp $
 * 
 * Copyright (C) 2005, Cladonia Ltd. All rights reserved.
 * 
 * This software is the proprietary information of Cladonia Ltd. Use is subject
 * to license terms.
 */

package com.cladonia.xngreditor;

import java.util.Date;
import java.util.List;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Collection;

import org.xml.sax.InputSource;

import com.l2fprod.common.swing.tips.DefaultTip;
import com.l2fprod.common.swing.tips.DefaultTipModel;
import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.FeedException;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.SyndFeedOutput;

/**
 * 
 * 
 * @version $Revision: 1.0 $, $Date: 5 Jun 2007 09:54:16 $
 * @author Thomas Curley <tcurley@cladonia.com>
 */
public class LatestNewsModel extends DefaultTipModel {

	private static final boolean DEBUG = false;
	private static final String FEED_FILE = "latest_news.feed";
	private static final String FEED_URL_STRING = "http://www.cladonia.com/tipoftheday/tipoftheday.xml";
	
		
	/**
	 * Initialise the class LatestNewsModel.java
	 */
	public LatestNewsModel() {

		
		// rss
		// http://www.quotationspage.com/data/qotd.rss
		try {
				SyndFeed loadedFeed = loadFeed();
				Date loadedFeedDate = null;
				if(loadedFeed != null) {
				
					loadedFeedDate = loadedFeed.getPublishedDate();
				}
				
				if(DEBUG) System.err.println("Retrieving feed " + FEED_URL_STRING);
				byte[] body = URLUtilities.readHttp(FEED_URL_STRING, null, null);
				SyndFeedInput parser = new SyndFeedInput();
				parser.setAllowDoctypes(false);
				SyndFeed feed = parser.build(new InputSource(new ByteArrayInputStream(body)));

				if(DEBUG) System.err.println(FEED_URL_STRING + " retrieved");
				if(DEBUG) System.err.println(FEED_URL_STRING + " has a title: " + feed.getTitle()
						+ " and contains " + feed.getEntries().size()
						+ " entries.");
				
							
				if(feed != null) {
					
					Date newFeedDate = feed.getPublishedDate();
					
					if((loadedFeedDate == null) || (newFeedDate.getTime() > loadedFeedDate.getTime())) { 
						List entries = feed.getEntries();
						for(int cnt=0;cnt<entries.size();++cnt) {
							SyndEntry entry = (SyndEntry) entries.get(cnt);
							if(DEBUG) System.out.println(" -"+cnt+"- "+entry.getTitle()+"\n\t"+entry.getDescription().getValue());
							
							this.add(new DefaultTip(entry.getTitle(), "<html><body><b>"+entry.getTitle()+"</b><p>"+entry.getDescription().getValue()+"</p></body></html>"));
						}
						
						saveFeed(feed);
					}
					else {
						if(DEBUG) System.out.println("loadedFeedDate: "+loadedFeedDate+" - newFeedDate: "+newFeedDate);
					}
					
				}
				else {
					if(DEBUG) System.out.println("Tipofthedaymodel feed is null");
				}

		} catch (Exception ex) {
			System.out.println("ERROR: " + ex.getMessage());
			if(DEBUG) ex.printStackTrace();
		}
		
	}
	
	public void saveFeed(SyndFeed feed) {
		SyndFeedOutput output = new SyndFeedOutput();
		
		File dir = new File( Main.XNGR_EDITOR_HOME);

		if ( !dir.exists()) {
			dir.mkdir();
		}
		
		File file = new File(dir, FEED_FILE);
		try {
			output.output(feed, file);
			
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (FeedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	public SyndFeed loadFeed() {
		File dir = new File( Main.XNGR_EDITOR_HOME);

		if ( !dir.exists()) {
			dir.mkdir();
		}
		
		File file = new File(dir, FEED_FILE);
		
		if(file.exists() == true) {
			
			SyndFeedInput input = new SyndFeedInput();
			input.setAllowDoctypes(false);
			
			
			try {
				
				SyndFeed feed = input.build(file);
				return(feed);
				
			} catch (FileNotFoundException e) {
				// TODO Auto-generated catch block
				//e.printStackTrace();
			} catch (IllegalArgumentException e) {
				// TODO Auto-generated catch block
				//e.printStackTrace();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				//e.printStackTrace();
			} catch (FeedException e) {
				// TODO Auto-generated catch block
				//e.printStackTrace();
			}
			
			
		}
		else {
			return(null);
		}
		
		return(null);		
	}
	
	/**
	 * Initialise the class LatestNewsModel.java
	 * 
	 * @param arg0
	 */
	public LatestNewsModel(Tip[] arg0) {

		super(arg0);
		// TODO Auto-generated constructor stub
	}

	/**
	 * Initialise the class LatestNewsModel.java
	 * 
	 * @param arg0
	 */
	public LatestNewsModel(Collection arg0) {

		super(arg0);
		// TODO Auto-generated constructor stub
	}

}
