package org.dromara.job.snailjob;

import com.aizuda.snailjob.client.job.core.annotation.JobExecutor;
import com.aizuda.snailjob.client.job.core.dto.JobArgs;
import com.aizuda.snailjob.model.dto.ExecuteResult;
import com.ygm.mall.api.RemoteMallGroupBuyJobService;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.stereotype.Component;

/**
 * 团购截止时间到期下架（调用 ygm-mall Dubbo）。
 */
@Component
@JobExecutor(name = "mallGroupBuyExpireJob")
public class MallGroupBuyExpireJob {

    @DubboReference(timeout = 15000, retries = 0, check = false)
    private RemoteMallGroupBuyJobService remoteMallGroupBuyJobService;

    public ExecuteResult jobExecute(JobArgs jobArgs) {
        int n = remoteMallGroupBuyJobService.expireEndedGroupBuys();
        return ExecuteResult.success("expiredCount=" + n);
    }
}
