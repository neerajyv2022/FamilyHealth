import {
  CanActivate,
  ExecutionContext,
  Injectable,
  UnauthorizedException,
} from '@nestjs/common';
import type { DecodedIdToken } from 'firebase-admin/auth';
import { getAuth } from '../../config/firebase.config';

/**
 * Verifies the Firebase JWT without requiring the caller to have a DB record.
 * Use on endpoints that create a user (register, join-household).
 */
@Injectable()
export class FirebaseTokenGuard implements CanActivate {
  async canActivate(context: ExecutionContext): Promise<boolean> {
    const request = context.switchToHttp().getRequest<{
      headers: Record<string, string>;
      firebaseUid: string;
    }>();

    const authHeader = request.headers['authorization'];
    if (!authHeader?.startsWith('Bearer ')) {
      throw new UnauthorizedException('Missing Bearer token');
    }

    const idToken = authHeader.slice(7);
    let decoded: DecodedIdToken;
    try {
      decoded = await getAuth().verifyIdToken(idToken, true);
    } catch {
      throw new UnauthorizedException('Invalid or expired Firebase token');
    }

    request.firebaseUid = decoded.uid;
    return true;
  }
}
