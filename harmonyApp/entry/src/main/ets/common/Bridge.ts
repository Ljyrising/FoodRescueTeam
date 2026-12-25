import { preferences } from '@kit.ArkData';
import { http } from '@kit.NetworkKit';
import { util } from '@kit.ArkTS';
import { hilog } from '@kit.PerformanceAnalysisKit';

const DOMAIN = 0x0001;
const TAG = 'KmpBridge';
const STORE_NAME = 'food_rescue_store';

// 说明：本文件使用 .ts 而非 .ets，因为需要把桥接函数挂到全局对象上供 Kotlin/Native
// 通过 NAPI 查找；ArkTS 的 .ets 严格模式禁止访问 globalThis（arkts-no-globalthis）。

let store: preferences.Preferences | undefined = undefined;
const textEncoder = new util.TextEncoder();
const base64Helper = new util.Base64Helper();

function ensureStore(context: object): preferences.Preferences | undefined {
  if (store === undefined) {
    try {
      store = preferences.getPreferencesSync(context as ESObject, { name: STORE_NAME });
    } catch (e) {
      hilog.error(DOMAIN, TAG, 'getPreferencesSync failed: %{public}s', JSON.stringify(e));
      store = undefined;
    }
  }
  return store;
}

function encodeBody(result: string | Object | ArrayBuffer): string {
  try {
    if (result instanceof ArrayBuffer) {
      return base64Helper.encodeToStringSync(new Uint8Array(result));
    }
    if (typeof result === 'string') {
      return base64Helper.encodeToStringSync(textEncoder.encodeInto(result));
    }
  } catch (e) {
    hilog.error(DOMAIN, TAG, 'encodeBody failed: %{public}s', JSON.stringify(e));
  }
  return '';
}

type HttpCallback = (ok: boolean, status: number, bodyBase64: string) => void;

function kmpHttpGet(url: string, headersJson: string, callback: HttpCallback): void {
  let header: Record<string, string> = {};
  try {
    const parsed = JSON.parse(headersJson) as Record<string, string>;
    if (parsed !== null && parsed !== undefined) {
      header = parsed;
    }
  } catch (e) {
    hilog.warn(DOMAIN, TAG, 'invalid headers json: %{public}s', JSON.stringify(e));
  }

  const request = http.createHttp();
  request.request(url, {
    method: http.RequestMethod.GET,
    header: header,
    expectDataType: http.HttpDataType.ARRAY_BUFFER,
    connectTimeout: 10000,
    readTimeout: 15000,
  }).then((response: http.HttpResponse) => {
    const status = response.responseCode;
    const body = encodeBody(response.result as string | Object | ArrayBuffer);
    request.destroy();
    // ok 仅表示传输成功；非 2xx 状态码照常返回给数据层处理
    callback(true, status, body);
  }).catch((err: Object) => {
    hilog.warn(DOMAIN, TAG, 'http request failed: %{public}s', JSON.stringify(err));
    request.destroy();
    callback(false, 0, '');
  });
}

/**
 * 把本地存储与 HTTP 能力挂到全局对象上，供 Kotlin/Native 侧通过 NAPI 调用。
 * 必须在 UI 页面运行时（Index.ets）调用，确保与 libentry.so / libkn.so 使用同一个 napi_env。
 */
export function installKmpBridge(context: object): void {
  ensureStore(context);
  const g = globalThis as Record<string, unknown>;

  g.__kmpStoreGet = (key: string): string => {
    const prefs = store;
    if (prefs === undefined) {
      return '';
    }
    try {
      const value = prefs.getSync(key, '');
      return typeof value === 'string' ? value : '';
    } catch (e) {
      hilog.error(DOMAIN, TAG, 'store get failed: %{public}s', JSON.stringify(e));
      return '';
    }
  };

  g.__kmpStoreSet = (key: string, value: string): string => {
    const prefs = store;
    if (prefs === undefined) {
      return '0';
    }
    try {
      prefs.putSync(key, value);
      prefs.flushSync();
      return '1';
    } catch (e) {
      hilog.error(DOMAIN, TAG, 'store set failed: %{public}s', JSON.stringify(e));
      return '0';
    }
  };

  g.__kmpStoreDelete = (key: string): string => {
    const prefs = store;
    if (prefs === undefined) {
      return '0';
    }
    try {
      prefs.deleteSync(key);
      prefs.flushSync();
      return '1';
    } catch (e) {
      hilog.error(DOMAIN, TAG, 'store delete failed: %{public}s', JSON.stringify(e));
      return '0';
    }
  };

  g.__kmpHttpGet = (url: string, headersJson: string, callback: HttpCallback): void => {
    kmpHttpGet(url, headersJson, callback);
  };

  hilog.info(DOMAIN, TAG, 'kmp bridge installed');
}
