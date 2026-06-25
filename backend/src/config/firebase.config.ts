import {
  App,
  cert,
  getApp,
  getApps,
  initializeApp,
} from 'firebase-admin/app';
import { getAuth } from 'firebase-admin/auth';

let initialized = false;

export function initFirebase(): App {
  if (initialized || getApps().length > 0) {
    initialized = true;
    return getApp();
  }

  const b64 = process.env.FIREBASE_SERVICE_ACCOUNT_B64;
  if (!b64) throw new Error('FIREBASE_SERVICE_ACCOUNT_B64 is required');

  const serviceAccount = JSON.parse(
    Buffer.from(b64, 'base64').toString('utf-8'),
  ) as Record<string, string>;

  initializeApp({
    credential: cert(serviceAccount),
    storageBucket: `${process.env.FIREBASE_PROJECT_ID}.appspot.com`,
  });

  initialized = true;
  return getApp();
}

export { getAuth };
