import { addressApi } from "@/api/addressApi";
import type { UserAddressApi } from "@/types";

export async function resolveCheckoutAddress(
  userId: number,
  preferredAddressId: number | null,
): Promise<UserAddressApi | null> {
  if (preferredAddressId != null && !Number.isNaN(preferredAddressId)) {
    try {
      const one = await addressApi.getById(preferredAddressId);
      if (one && one.userId === userId) {
        return one;
      }
    } catch {
      /* 忽略无效 id */
    }
  }
  const p = await addressApi.page({ pageNum: 1, pageSize: 50, userId });
  const rows = p.records || [];
  return rows.find((x) => x.isDefault === 1) ?? rows[0] ?? null;
}

export const addressService = addressApi;
