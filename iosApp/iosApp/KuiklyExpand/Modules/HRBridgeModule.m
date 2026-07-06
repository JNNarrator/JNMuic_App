#import "HRBridgeModule.h"

@implementation HRBridgeModule

+ (void)load {
    // Kuikly 2.1.1 auto-registers modules via KSP, no manual registration needed
}

- (NSString *)moduleName {
    return @"JNBridgeModule";
}

@end
