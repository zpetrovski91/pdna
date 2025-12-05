package com.prtech.pdna;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.HashMap;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonIOException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.prtech.svarog_interfaces.IPerunPlugin;
import com.prtech.svarog_interfaces.ISvCore;

public class BundleInfo implements IPerunPlugin {

	static final Logger log4j = LogManager.getLogger(BundleInfo.class.getName());

	@Override
	public int getVersion() {
		return 76;
	}

	@Override
	public String getContextName() {
		return "/dala/";
	}

	@Override
	public String getJsPluginUrl() {
		return null;
	}

	@Override
	public String getIconPath() {
		return null;
	}

	@Override
	public String getLabelCode() {
		return "dala";
	}

	@Override
	public String getPermissionCode() {
		return null;
	}

	@Override
	public int getSortOrder() {
		return 0;
	}

	@Override
	public JsonObject getMenu(JsonObject existingMenu, ISvCore core) {
		JsonObject result = null;
		if (existingMenu == null) {
			Gson gson = new Gson();
			JsonElement json = null;
			try {
				json = gson.fromJson(new FileReader("ModuleMenu.json"), JsonElement.class);
			} catch (JsonSyntaxException | JsonIOException | FileNotFoundException e) {
				log4j.error(e);
			}
			String confJson = gson.toJson(json);
			JsonObject myJson = new JsonParser().parse(confJson).getAsJsonObject();
			BundleMenu bdm = new BundleMenu(myJson, "dala.module_menu.navigation", "dala.module_menu.items", core);
			result = bdm.getResult().getAsJsonObject();
		}
		return result;
	}

	@Override
	public boolean replaceMenuOnNew() {
		return false;
	}

	@Override
	public JsonObject getContextMenu(HashMap<String, String> contextMap, JsonObject existingMenu, ISvCore core) {
		JsonObject result = null;
		if (existingMenu == null && contextMap != null) {
			String contextMenuCode = contextMap.get("contextMenuCode");
			if (contextMenuCode != null) {
				Gson gson = new Gson();
				JsonElement json = null;
				try {
					json = gson.fromJson(new FileReader("ModuleMenu.json"), JsonElement.class);
				} catch (JsonSyntaxException | JsonIOException | FileNotFoundException e) {
					log4j.error(e);
				}
				String confJson = gson.toJson(json);
				JsonObject myJson = new JsonParser().parse(confJson).getAsJsonObject();
				BundleMenu bdm = new BundleMenu(myJson, "dala.module_menu.navigation", contextMenuCode, core);
				result = bdm.getResult().getAsJsonObject();
			}
		}
		return result;
	}

	@Override
	public boolean replaceContextMenuOnNew() {
		return false;
	}

	@Override
	public List<String> dependencies() {
		// TODO Auto-generated method stub
		return null;
	}

}
