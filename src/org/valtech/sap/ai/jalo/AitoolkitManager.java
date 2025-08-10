/*
 * Copyright (c) 2023 SAP SE or an SAP affiliate company. All rights reserved
 */
package org.valtech.sap.ai.jalo;

import org.valtech.sap.ai.constants.AitoolkitConstants;
import de.hybris.platform.jalo.JaloSession;
import de.hybris.platform.jalo.extension.ExtensionManager;

public class AitoolkitManager extends GeneratedAitoolkitManager
{
	public static final AitoolkitManager getInstance()
	{
		ExtensionManager em = JaloSession.getCurrentSession().getExtensionManager();
		return (AitoolkitManager) em.getExtension(AitoolkitConstants.EXTENSIONNAME);
	}
	
}
