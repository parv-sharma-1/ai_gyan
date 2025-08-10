package org.valtech.sap.ai.cronjobs;

import de.hybris.platform.core.model.product.ProductModel;
import de.hybris.platform.core.model.user.EmployeeModel;
import de.hybris.platform.cronjob.enums.CronJobResult;
import de.hybris.platform.cronjob.enums.CronJobStatus;
import de.hybris.platform.cronjob.model.CronJobModel;
import de.hybris.platform.europe1.model.PriceRowModel;
import de.hybris.platform.ordersplitting.model.StockLevelModel;
import de.hybris.platform.servicelayer.cronjob.AbstractJobPerformable;
import de.hybris.platform.servicelayer.cronjob.PerformResult;
import de.hybris.platform.servicelayer.model.ModelService;
import de.hybris.platform.servicelayer.search.FlexibleSearchQuery;
import de.hybris.platform.servicelayer.search.FlexibleSearchService;
import de.hybris.platform.servicelayer.search.SearchResult;
import org.valtech.sap.ai.services.OpenAiIntegrationService;

import javax.annotation.Resource;
import java.util.stream.Collectors;

public class OpenAiIntegratedDiscountsJob extends AbstractJobPerformable<CronJobModel> {

    @Resource
    private FlexibleSearchService flexibleSearchService;

    @Resource
    private OpenAiIntegrationService openAiIntegrationService;

    @Resource
    private ModelService modelService;

    @Override
    public PerformResult perform(CronJobModel cronJobModel) {
        FlexibleSearchQuery query = new FlexibleSearchQuery("Select {p.pk} from {Product as p} where {p.remarks} is not null");
        SearchResult<ProductModel> result = flexibleSearchService.search(query);
        FlexibleSearchQuery queryUser = new FlexibleSearchQuery("Select {p.pk} from {Employee as p} where {p.uid} = 'admin'");
        SearchResult<EmployeeModel> employeeResult = flexibleSearchService.search(queryUser);
        result.getResult().stream().forEach(productModel -> addDiscountsToProducts(productModel, employeeResult.getResult().stream().findFirst().orElse(null)));
        return new PerformResult(CronJobResult.SUCCESS, CronJobStatus.FINISHED);
    }

    private void addDiscountsToProducts(final ProductModel productModel, EmployeeModel employeeModel) {

        productModel.getEurope1Prices().forEach(priceRowModel -> {
            final String response = openAiIntegrationService.chat("Please suggest a market competitive price (reduce the given price) for the product and current price based on available " +
                    "stock and description,return only price value in response Price: "+priceRowModel.getPrice()+" Currency:"+priceRowModel.getCurrency().getSymbol()
                    +" Product stock"+productModel.getStockLevels().stream().mapToInt(StockLevelModel::getAvailable).sum()+" Product description is:"+productModel.getDescription());
            //priceRowModel.setSuggestedPrice(Double.valueOf(response.replaceAll("[^0-9\\.]", "")));
            //modelService.save(priceRowModel);
            addAdminPriceRow(priceRowModel,Double.valueOf(response.replaceAll("[^0-9\\.]", "")), employeeModel );
        });
    }

    private void  addAdminPriceRow(final PriceRowModel priceRowModel, final double newPrice, final EmployeeModel employeeModel) {
        PriceRowModel newPriceRowModel = modelService.create(PriceRowModel.class);
        newPriceRowModel.setChannel(priceRowModel.getChannel());
        newPriceRowModel.setCurrency(priceRowModel.getCurrency());
        newPriceRowModel.setCatalogVersion(priceRowModel.getCatalogVersion());
        newPriceRowModel.setNet(priceRowModel.getNet());
        newPriceRowModel.setProduct(priceRowModel.getProduct());
        newPriceRowModel.setProductId(priceRowModel.getProductId());
        newPriceRowModel.setProductMatchQualifier(priceRowModel.getProductMatchQualifier());
        newPriceRowModel.setStartTime(priceRowModel.getStartTime());
        newPriceRowModel.setPg(priceRowModel.getPg());
        newPriceRowModel.setEndTime(priceRowModel.getEndTime());
        newPriceRowModel.setUnit(priceRowModel.getUnit());
        newPriceRowModel.setOwner(priceRowModel.getOwner());
        newPriceRowModel.setUser(employeeModel);
        newPriceRowModel.setPrice(newPrice);
        modelService.save(newPriceRowModel);
    }
}
