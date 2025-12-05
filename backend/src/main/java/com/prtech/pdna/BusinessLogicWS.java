package com.prtech.pdna;

import com.google.gson.JsonObject;
import com.prtech.svarog.I18n;
import com.prtech.svarog.SvException;
import com.prtech.svarog.SvReader;
import com.prtech.svarog.SvSecurity;
import com.prtech.svarog_common.ResponseHandler;
import com.prtech.svarog_common.ResponseHandler.MessageType;

public class BusinessLogicWS {
	@SuppressWarnings("deprecation")
	public JsonObject loginUser(String username, String password) throws SvException {
		ResponseHandler jrh = new ResponseHandler();
		SvReader svr = null;
		try (SvSecurity svsec = new SvSecurity();) {
			if (!(username == null || password == null)) {
				String token = svsec.logon(username.toUpperCase(), password.toUpperCase());
				svr = new SvReader(token);
				JsonObject combo = new JsonObject();
				combo.addProperty("token", token);
				if (svr.isAdmin()) {
					combo.addProperty("redirect", "/MODULE_MENU");
				}
				jrh.create(MessageType.SUCCESS, I18n.getText("login.success"), I18n.getText("login.success"), combo);
			}
		} catch (SvException e) {
			throw (e);
		} finally {
			if (svr != null)
				svr.release();
		}
		return jrh.getAll();
	}
}