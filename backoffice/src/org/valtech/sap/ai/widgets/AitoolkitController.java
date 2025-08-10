/*
 * Copyright (c) 2020 SAP SE or an SAP affiliate company. All rights reserved
 */
package org.valtech.sap.ai.widgets;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.select.annotation.WireVariable;
import org.zkoss.zul.Label;

import com.hybris.cockpitng.util.DefaultWidgetController;

import org.valtech.sap.ai.services.AitoolkitService;


public class AitoolkitController extends DefaultWidgetController
{
	private static final long serialVersionUID = 1L;
	private Label label;

	@WireVariable
	private transient AitoolkitService aitoolkitService;

	@Override
	public void initialize(final Component comp)
	{
		super.initialize(comp);
		label.setValue(aitoolkitService.getHello() + " AitoolkitController");
	}
}
