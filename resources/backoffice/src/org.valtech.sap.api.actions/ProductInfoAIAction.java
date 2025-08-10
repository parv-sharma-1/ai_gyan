package backoffice.src.org.valtech.sap.api.actions;

import com.hybris.cockpitng.actions.ActionContext;
import com.hybris.cockpitng.actions.ActionResult;
import com.hybris.cockpitng.actions.CockpitAction;
import de.hybris.platform.core.model.product.ProductModel;
import org.valtech.sap.ai.services.OpenAiIntegrationService;
import org.zkoss.zul.Messagebox;

import javax.annotation.Resource;

public class ProductInfoAIAction implements CockpitAction<ProductModel, Object> {

    @Resource
    private OpenAiIntegrationService openAiIntegrationService;

    @Override
    public ActionResult<ProductModel> perform(final ActionContext<ProductModel> ctx)
    {
        ActionResult<ProductModel> result = null;
        final ProductModel data = ctx.getData();
        if (data != null)
        {
            result = new ActionResult<ProductModel>(ActionResult.SUCCESS, ctx.getLabel("message", new Object[] { data }));
        }
        else
        {
            result = new ActionResult<ProductModel>(ActionResult.ERROR);
        }
        Messagebox.show(result.getData() + " (" + result.getResultCode() + ")");

        return result;
    }

    @Override
    public boolean canPerform(final ActionContext<ProductModel> ctx)
    {
        final Object data = ctx.getData();
        return (data instanceof ProductModel) && ProductModel != null;
    }

    @Override
    public boolean needsConfirmation(final ActionContext<ProductModel> ctx)
    {
        return true;
    }

    @Override
    public String getConfirmationMessage(final ActionContext<ProductModel> ctx)
    {
        return ctx.getLabel("confirmation.message");
    }

}
