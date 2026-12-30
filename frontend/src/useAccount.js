import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "./api";

export function money(value) {
  return Number(value).toLocaleString("en-IN", { style: "currency", currency: "INR" });
}

export default function useAccount(withHistory = false) {
  const navigate = useNavigate();
  const [state, setState] = useState({});
  useEffect(() => {
    const controller = new AbortController();
    const options = { signal: controller.signal };
    async function load() {
      try {
        const { data: account } = await api.get("/accounts/me", options);
        const history = withHistory
          ? (await api.get("/transactions/" + account.accountNumber, options)).data
          : [];
        if (!controller.signal.aborted) setState({ account, history });
      } catch (error) {
        if (!controller.signal.aborted) {
          const status = error.response?.status;
          const missingAccount = status === 404 && error.config?.url === "/accounts/me";
          if (missingAccount || status === 401 || status === 403) {
            navigate("/login", {
              replace: true,
              state: { notice: missingAccount
                ? "Please sign in again to set up your customer account or open the admin dashboard."
                : "Please sign in again to continue." },
            });
            return;
          }
          setState({ error: error.response?.data?.message || "Unable to load account. Please sign in again." });
        }
      }
    }
    load();
    return () => controller.abort();
  }, [withHistory, navigate]);
  return state;
}
