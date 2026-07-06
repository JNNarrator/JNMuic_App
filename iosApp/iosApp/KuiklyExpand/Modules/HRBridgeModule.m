#import "HRBridgeModule.h"

@implementation HRBridgeModule

+ (void)load {
    [KuiklyRenderModuleManager registerModule:self];
}

- (NSString *)moduleName {
    return @"JNBridgeModule";
}

@end
