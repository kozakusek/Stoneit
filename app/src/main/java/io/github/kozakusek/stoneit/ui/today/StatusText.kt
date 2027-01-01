package io.github.kozakusek.stoneit.ui.today

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import io.github.kozakusek.stoneit.R
import io.github.kozakusek.stoneit.schedule.Period
import io.github.kozakusek.stoneit.ui.timeFormat

@Composable
fun statusText(status: RowStatus): String = when (status) {
    is RowStatus.NextAt ->
        stringResource(R.string.status_next_at, timeFormat(LocalContext.current).format(status.time))
    is RowStatus.RightAfter -> stringResource(R.string.status_right_after, status.cue)
    is RowStatus.Counted -> stringResource(
        status.per.pick(R.string.status_counted_day, R.string.status_counted_week, R.string.status_counted_month),
        status.done,
        status.target,
    )
    RowStatus.DoneToday -> stringResource(R.string.status_done_today)
    is RowStatus.AllTimesDone ->
        if (status.times == 2) {
            stringResource(R.string.status_both_times_done)
        } else {
            stringResource(R.string.status_all_times_done, status.times)
        }
    is RowStatus.GoalMet -> stringResource(
        status.per.pick(R.string.status_goal_met_day, R.string.status_goal_met_week, R.string.status_goal_met_month),
        status.done,
    )
    is RowStatus.WithinLimit -> stringResource(
        status.per.pick(
            R.string.status_within_limit_day,
            R.string.status_within_limit_week,
            R.string.status_within_limit_month,
        ),
        status.done,
        status.limit,
    )
    is RowStatus.LimitIs -> stringResource(
        status.per.pick(R.string.status_limit_is_day, R.string.status_limit_is_week, R.string.status_limit_is_month),
        status.done,
        status.limit,
    )
    RowStatus.NothingPlanned -> stringResource(R.string.status_nothing_planned)
    is RowStatus.Unplanned -> stringResource(R.string.status_unplanned, status.done)
}

private fun Period.pick(@StringRes day: Int, @StringRes week: Int, @StringRes month: Int): Int = when (this) {
    Period.DAY -> day
    Period.WEEK -> week
    Period.MONTH -> month
}
