package com.prtech.pdna;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.prtech.svarog_interfaces.ISvCore;
import com.prtech.svarog_interfaces.MenuGenerator;

public class BundleMenu extends MenuGenerator {

	Gson gson = new Gson();
	JsonArray result = new JsonArray();

	public BundleMenu(JsonObject initialJsonObject, String moduleTitle, String menuTitle, ISvCore svr) {
		super(initialJsonObject, moduleTitle, menuTitle, svr);
		result = super.getResult();
	}

}