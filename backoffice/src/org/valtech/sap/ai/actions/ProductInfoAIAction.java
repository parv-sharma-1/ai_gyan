package org.valtech.sap.ai.actions;

import com.hybris.cockpitng.actions.ActionContext;
import com.hybris.cockpitng.actions.ActionResult;
import com.hybris.cockpitng.actions.CockpitAction;
import de.hybris.platform.core.model.product.ProductModel;
import de.hybris.platform.customerreview.model.CustomerReviewModel;
import de.hybris.platform.servicelayer.model.ModelService;
import org.valtech.sap.ai.services.OpenAiIntegrationService;
import org.zkoss.zul.Messagebox;

import javax.annotation.Resource;
import java.util.Locale;
import java.util.stream.Collectors;

public class ProductInfoAIAction implements CockpitAction<ProductModel, ProductModel> {

    @Resource
    private OpenAiIntegrationService openAiIntegrationService;

    @Resource
    private ModelService modelService;

    @Override
    public ActionResult<ProductModel> perform(final ActionContext<ProductModel> ctx)
    {
        ActionResult<ProductModel> result = null;
        final ProductModel data = ctx.getData();
        addFieldsWithAI(data);
        if (data != null)
        {
            result = new ActionResult<ProductModel>(ActionResult.SUCCESS, ctx.getData());
        }
        else
        {
            result = new ActionResult<ProductModel>(ActionResult.ERROR);
        }
        Messagebox.show(result.getData() + " (" + result.getResultCode() + ")");

        return result;
    }

    private void addFieldsWithAI(ProductModel data) {
        String frenchDescr = openAiIntegrationService.chat("Give the French Translation for: " + data.getDescription(Locale.ENGLISH));
        String germanDescr = openAiIntegrationService.chat("Give the German Translation for: " + data.getDescription(Locale.ENGLISH));
        data.setDescription(frenchDescr,Locale.FRENCH);
        data.setDescription(germanDescr, Locale.GERMAN);
        String reviewTextCombined = data.getProductReviews().stream().map(CustomerReviewModel::getComment).collect(Collectors.joining(", "));
        String reviewSummary = openAiIntegrationService.chat("Adding the concatenated reviews separated by a sequence of 3 commas, Create a review summary of 50 lines and return. Concatenated reviews are as follows: "+ reviewTextCombined);
        data.setRemarks(reviewSummary);
        modelService.save(data);
    }

    @Override
    public boolean canPerform(final ActionContext<ProductModel> ctx)
    {
        final Object data = ctx.getData();
        return (data instanceof ProductModel) && data != null;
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
