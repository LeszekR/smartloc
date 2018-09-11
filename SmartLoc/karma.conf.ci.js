// Karma configuration
// Generated on Mon Aug 20 2018 16:12:08 GMT+0200 (Środkowoeuropejski czas letni)

module.exports = function (config) {
    config.set({

        // base path that will be used to resolve all patterns (eg. files, exclude)
        basePath: '',

        // frameworks to use
        // available frameworks: https://npmjs.org/browse/keyword/karma-adapter
        frameworks: ['jasmine'],

        // list of files / patterns to load in the browser
        files: [
            './src/js/components/*.js',
            './test/jasmine/spec/**/*[sS]pec.js'
        ],

        // list of files / patterns to exclude
        exclude: [
            './src/lib/**',
            './testingFuncs/**'
        ],

        // preprocess matching files before serving them to the browser
        // available preprocessors: https://npmjs.org/browse/keyword/karma-preprocessor
        preprocessors: {},

        // test results reporter to use
        // possible values: 'dots', 'progress'
        // available reporters: https://npmjs.org/browse/keyword/karma-reporter
        reporters: ['coverage-istanbul'],
        reporters = ['dots', 'junit'],
        junitReporter = {
          outputFile: 'test-results.xml'
        },
        // web server port
        port: 9876,

        // enable / disable colors in the output (reporters and logs)
        colors: true,

        // level of logging
        // possible values: config.LOG_DISABLE || config.LOG_ERROR || config.LOG_WARN || config.LOG_INFO || config.LOG_DEBUG
//        logLevel: config.LOG_INFO,
        logLevel: config.LOG_DEBUG,

        // enable / disable watching file and executing tests whenever any file changes
        autoWatch: false,

        // start these browsers
        // available browser launchers: https://npmjs.org/browse/keyword/karma-launcher
        // 
        // trifleJS - launcher of headless IE - requires installed Visual C++ 2008 SP1 Redistributable x86
//        browsers: ['ChromeHeadless', 'FirefoxHeadless', 'PhantomJS', 'trifleJS'],        
//        browsers: ['ChromeHeadless', 'FirefoxHeadless', 'PhantomJS'],
        browsers: ['ChromeHeadlessCustom', 'FirefoxHeadless'],
//        browsers: ['PhantomJS'],
        customLaunchers: {
            ChromeHeadlessCustom: {
                base: 'ChromeHeadless',
                flags: ['--no-sandbox']
            }
        },

        // Continuous Integration mode
        // if true, Karma captures browsers, runs the tests and exits
        singleRun: true,

        // Concurrency level
        // how many browser should be started simultaneous
        concurrency: Infinity
    })
}
