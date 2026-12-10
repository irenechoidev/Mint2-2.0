package org.minttwo.data.dataclients;

import lombok.NonNull;
import org.minttwo.data.DataClient;
import org.minttwo.data.Db;
import org.minttwo.data.models.MonthlySummaryModel;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class MonthlySummaryClient extends DataClient<MonthlySummaryModel> {

    public MonthlySummaryClient(Db db) {
        super(db, MonthlySummaryModel.class);
    }

    public void save(@NonNull MonthlySummaryModel model) {
        model.setId(UUID.randomUUID().toString());
        model.setCreatedAt(LocalDateTime.now());
        this.insert(model);
    }

    public List<MonthlySummaryModel> loadByAccountId(@NonNull String accountId) {
        return this.getByField("accountId", accountId);
    }

    public MonthlySummaryModel loadByAccountIdAndMonth(@NonNull String accountId, @NonNull String month) {
        return this.getByField("accountId", accountId).stream()
                .filter(s -> s.getMonth().equals(month))
                .findFirst()
                .orElse(null);
    }
}