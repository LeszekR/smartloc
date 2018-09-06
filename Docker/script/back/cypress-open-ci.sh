cd /var/www; 
echo "beginning in: `pwd`"; 
echo '============ CYPRESS RUN ==========='; 
/node_modules/.bin/cypress run; 
tail -f /dev/null;