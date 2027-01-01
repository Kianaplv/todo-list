package todo.service;

import todo.domain.AuthenticationException;
import todo.domain.UserId;

/** نمای فقط‌خواندنی نشست برای سرویس‌هایی که فقط باید بدانند چه کسی وارد شده است. */
public interface CurrentUser {
    /** @throws AuthenticationException اگر کسی وارد نشده باشد */
    UserId requireId();
}
