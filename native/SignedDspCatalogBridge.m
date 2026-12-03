#import <Foundation/Foundation.h>
#import <CommonCrypto/CommonDigest.h>
#include "SignedDspCatalog.h"
#if BW_LIVE_GRID_DSP
#include "SignedDspRuntimeBridge.h"
#endif

_Static_assert(sizeof(BWSignedDspSymbols) == 0x68, "Signed dispatch descriptor size changed");
_Static_assert(offsetof(BWSignedDspSymbols, sizeof_) == 0x38, "Signed dispatch size field changed");
_Static_assert(offsetof(BWSignedDspSymbols, static_deinit) == 0x60, "Signed dispatch lifecycle field changed");

const BWSignedDspSymbols *BWSignedDspLookupForEngine(
    const void *ir, size_t irSize, const char *cacheKey, size_t cacheKeySize
) {
    const BWSignedDspSymbols *processor = BWSignedDspLookup(ir, irSize);
    if (!ir || irSize > UINT32_MAX) return processor;
    if (!cacheKey) {
        cacheKey = "";
        cacheKeySize = 0;
    }
#if BW_LIVE_GRID_DSP
    if (!processor) {
        char reason[256] = {0};
        processor = BWSignedDspRuntimeLookup(ir, irSize, reason, sizeof(reason));
        if (processor) {
            fprintf(stderr, "Signed DSP interpreter ready: cache=%.*s\n",
                    (int)MIN(cacheKeySize, 64), cacheKey);
            return processor;
        }
        fprintf(stderr, "Signed DSP interpreter unavailable: cache=%.*s reason=%s\n",
                (int)MIN(cacheKeySize, 64), cacheKey, reason);
    }
#endif
    const char *outputPath = getenv("BW_SIGNED_DSP_CAPTURE_DIR");
    if (outputPath && !processor) {
        @autoreleasepool {
            unsigned char hash[CC_SHA256_DIGEST_LENGTH];
            CC_SHA256(ir, (CC_LONG)irSize, hash);
            char hex[2 * sizeof(hash) + 1] = {0};
            for (size_t index = 0; index < sizeof(hash); ++index)
                snprintf(hex + 2 * index, 3, "%02x", hash[index]);

            NSString *key = [[NSString alloc] initWithBytes:cacheKey
                length:cacheKeySize encoding:NSUTF8StringEncoding] ?: @"";
            NSString *keyNote = [key stringByAppendingString:@"\n"];
            NSString *base = [@(outputPath) stringByAppendingPathComponent:@(hex)];
            NSData *source = [NSData dataWithBytes:ir length:irSize];
            const BOOL saved = [source writeToFile:[base stringByAppendingPathExtension:@"ll"] atomically:YES];
            if (saved) {
                [keyNote writeToFile:[base stringByAppendingPathExtension:@"cache-key"]
                    atomically:YES encoding:NSUTF8StringEncoding error:NULL];
            }
            fprintf(stderr, "Signed DSP catalog miss: cache=%.*s ir=%s bytes=%zu saved=%d\n",
                    (int)MIN(cacheKeySize, 64), cacheKey, hex, irSize, saved);
        }
    } else {
        fprintf(stderr, "Signed DSP catalog %s: cache=%.*s\n",
                processor ? "hit" : "miss", (int)MIN(cacheKeySize, 64), cacheKey);
    }
    return processor;
}
