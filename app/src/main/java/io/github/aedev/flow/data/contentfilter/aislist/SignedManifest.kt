package io.github.aedev.flow.data.contentfilter.aislist

import org.bouncycastle.math.ec.rfc8032.Ed25519

private const val KEY_SIZE = 32
private const val SIGNATURE_SIZE = 64

/**
 * Ed25519 check of a signed list manifest: the key must be a canonical point of order L, and so
 * must the signature, before the signature itself is checked over [message].
 */
internal fun verifySignedManifest(
    publicKey: ByteArray,
    message: ByteArray,
    signature: ByteArray,
): Boolean =
    signature.size == SIGNATURE_SIZE &&
        publicKey.size == KEY_SIZE &&
        Ed25519.validatePublicKeyFull(publicKey, 0) &&
        Ed25519.validatePublicKeyFull(signature, 0) &&
        Ed25519.verify(signature, 0, publicKey, 0, message, 0, message.size)
